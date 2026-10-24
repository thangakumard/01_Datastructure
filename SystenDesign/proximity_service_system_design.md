# System Design Interview: Design a Proximity Service

## 1. What are we building?

A **Proximity Service** finds nearby businesses/places/entities around a user's geographic location.

Typical examples:

- Find restaurants within 5 km
- Find nearby EV charging stations
- Find stores around the user
- Find delivery drivers near a customer
- Find hospitals/pharmacies nearby

For this interview, assume the API supports:

> "Give me the nearest places of type X within radius R, optionally filtered by attributes."

The most important design challenge is **geospatial indexing at large scale**.

---

# 2. How to start the interview

A strong opening answer:

> "I'll first clarify the functional and non-functional requirements, estimate scale, define the API, then design the geospatial indexing and query path. The core of the design will be a spatial partitioning mechanism such as S2 cells or geohash, backed by a distributed key-value/search store. I'll also address radius expansion, hot cells, caching, consistency, and multi-region deployment."

This tells the interviewer you have a plan.

---

# 3. Requirements

## Functional requirements

### Core

1. Find places near a latitude/longitude.
2. Search within a specified radius.
3. Return results ordered by distance.
4. Support pagination.
5. Filter by category/type.
6. Optionally filter by:
   - Open/closed
   - Rating
   - Price
   - Features
   - Availability

### Place management

1. Create a place.
2. Update place information.
3. Update geographic coordinates.
4. Delete/deactivate a place.

### Optional extensions

Depending on interview time:

- Real-time driver proximity
- Route/travel-time distance
- Personalized ranking
- Availability-aware search
- Polygon/area search
- "Search as I move the map"

---

# 4. Non-functional requirements

Assume:

| Requirement | Target |
|---|---:|
| Availability | 99.99% |
| Search p95 | < 200 ms |
| Search p99 | < 500 ms |
| Read traffic | 100K QPS |
| Write traffic | 10K QPS |
| Consistency | Eventual for search index |
| Geographic coverage | Global |
| Horizontal scalability | Required |
| Disaster recovery | Multi-region |

For a real interview, explicitly say:

> "These numbers are assumptions. I'd adjust them based on the interviewer-provided scale."

---

# 5. Capacity estimation

Assume:

- 100 million places
- 100K search requests/sec at peak
- 10K place updates/sec
- Average place document: 1 KB

Raw place data:

```text
100M × 1 KB
≈ 100 GB
```

With indexes, replicas, metadata, and overhead, the actual storage could easily reach several hundred GB or multiple TB.

### Search traffic

100K QPS means:

```text
100,000 × 86,400
≈ 8.64 billion searches/day
```

This immediately tells us:

> We cannot scan all places for every request.

We need a **spatial index**.

---

# 6. High-level architecture

```text
                         ┌──────────────────┐
                         │      Clients     │
                         │ Mobile / Web / API│
                         └────────┬─────────┘
                                  │
                                  ▼
                         ┌──────────────────┐
                         │ API Gateway / LB │
                         └────────┬─────────┘
                                  │
                                  ▼
                    ┌──────────────────────────┐
                    │    Proximity Service     │
                    │                          │
                    │ - Validation             │
                    │ - Geo query planning     │
                    │ - Radius expansion       │
                    │ - Ranking                │
                    └───────┬───────────┬──────┘
                            │           │
                 ┌──────────▼───┐   ┌──▼───────────┐
                 │ Redis Cache  │   │ Search/Geo   │
                 │              │   │ Index        │
                 └──────────────┘   └──────┬───────┘
                                           │
                                  ┌────────▼────────┐
                                  │ Place Database  │
                                  │ Source of Truth │
                                  └─────────────────┘

       Write path
       ──────────

 Place Admin/API
       │
       ▼
┌─────────────────┐
│ Place Service   │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ Primary DB      │
└────────┬────────┘
         │ CDC/Event
         ▼
┌─────────────────┐
│ Kafka           │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ Indexers        │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ Geo Search Index│
└─────────────────┘
```

---

# 7. Core design decision: spatial indexing

The key problem is:

> Given `(latitude, longitude, radius)`, efficiently find nearby objects.

Two common approaches are:

1. **Geohash**
2. **S2 cells**

Either is acceptable in an interview.

I would choose **S2 cells** for a large global system because they provide hierarchical geographic partitioning and avoid some geohash boundary issues.

---

# 8. S2 / Geospatial cell concept

The Earth's surface is divided into hierarchical cells.

Conceptually:

```text
World
 │
 ├── Cell A
 │    ├── A1
 │    ├── A2
 │    ├── A3
 │    └── A4
 │
 ├── Cell B
 │    ├── B1
 │    ├── B2
 │    ├── B3
 │    └── B4
 │
 └── Cell C
```

A place gets mapped to a cell:

```text
Place
  │
  ▼
(lat, lon)
  │
  ▼
S2 Cell ID
  │
  ▼
Spatial partition
```

The query location is also mapped to cells.

Instead of searching the entire database:

```text
100M places
```

we search:

```text
Nearby cells
     ↓
Candidate places
     ↓
Exact distance calculation
     ↓
Sorted results
```

---

# 9. Why not just use latitude/longitude?

A naive approach might query:

```sql
SELECT *
FROM places
WHERE latitude BETWEEN ...
AND longitude BETWEEN ...
```

This has problems:

- Poor scaling
- Large candidate sets
- Longitude distance varies with latitude
- Difficult global partitioning
- Harder distributed sharding
- Polar regions create edge cases

A spatial index solves these problems.

---

# 10. Data model

## Place

```text
Place {
    placeId: UUID
    name: string
    category: string
    latitude: double
    longitude: double
    s2CellId: string
    address: string
    rating: double
    priceLevel: int
    status: ACTIVE | INACTIVE
    metadata: JSON
    updatedAt: timestamp
}
```

Important:

> Store latitude/longitude as the canonical coordinates. The S2 cell is an index attribute, not the source of truth.

---

# 11. Search index

Conceptually:

```text
GeoCellIndex

Partition Key:
    S2CellID

Sort / secondary dimensions:
    category
    placeId

Payload:
    placeId
    latitude
    longitude
    searchable metadata
```

Example:

```text
Cell: 89c25...

    restaurant
       ├── P1001
       ├── P1002
       └── P1003

    pharmacy
       ├── P2001
       └── P2002
```

For a search system such as OpenSearch/Elasticsearch, the equivalent implementation can use a native `geo_point` field and geo-distance queries.

---

# 12. API design

## Nearby search

```http
GET /v1/places/nearby
```

Parameters:

```text
lat
lon
radius
category
limit
cursor
```

Example:

```http
GET /v1/places/nearby?
    lat=47.6101&
    lon=-122.2015&
    radius=5000&
    category=restaurant&
    limit=20
```

Response:

```json
{
  "results": [
    {
      "placeId": "p123",
      "name": "Restaurant A",
      "distanceMeters": 320,
      "latitude": 47.611,
      "longitude": -122.20
    },
    {
      "placeId": "p456",
      "name": "Restaurant B",
      "distanceMeters": 710,
      "latitude": 47.615,
      "longitude": -122.19
    }
  ],
  "nextCursor": "..."
}
```

---

# 13. Search request flow

```text
Client
  │
  ▼
API Gateway
  │
  ▼
Proximity Service
  │
  ├── Validate lat/lon/radius
  │
  ├── Normalize request
  │
  ├── Check cache
  │
  ▼
Determine covering cells
  │
  ▼
Query spatial index
  │
  ▼
Retrieve candidates
  │
  ▼
Calculate exact distance
  │
  ▼
Filter by radius
  │
  ▼
Rank / sort
  │
  ▼
Return top N
```

---

# 14. Radius query algorithm

Suppose the user asks:

```text
lat = 47.61
lon = -122.20
radius = 5 km
```

### Step 1

Convert the point to an S2 cell.

### Step 2

Compute a covering of the 5 km circle.

```text
                 ┌───────────────┐
                 │     Cell      │
                 │       A       │
          ┌──────┼───────────────┼──────┐
          │      │       ●       │      │
          │  B   │    User       │  C   │
          │      │               │      │
          └──────┼───────────────┼──────┘
                 │       D       │
                 └───────────────┘
```

### Step 3

Query all covering cells.

### Step 4

These cells produce candidate places.

### Step 5

Calculate exact distance using latitude/longitude.

### Step 6

Discard candidates outside the requested radius.

### Step 7

Sort by distance/ranking.

---

# 15. Why do exact distance calculation?

Spatial cells are approximations.

A candidate may belong to a neighboring cell but actually be outside the requested radius.

Therefore:

```text
Cell filtering
      ↓
Candidate set
      ↓
Exact geographic distance
      ↓
Final results
```

For Earth-distance calculations, use the **Haversine formula** or an equivalent library implementation.

Conceptually:

```text
distance =
    great-circle distance(lat1, lon1, lat2, lon2)
```

Do not implement geographic mathematics yourself in production unless necessary; use a well-tested geo library.

---

# 16. Cell resolution problem

This is an important interview discussion.

### Cells too large

A 1 km query may retrieve:

```text
100,000 candidates
```

Bad.

### Cells too small

A 50 km query may require:

```text
thousands of cells
```

Also bad.

Therefore use **adaptive resolution**.

Example:

```text
Small radius
    ↓
Fine-grained cells

Large radius
    ↓
Coarser cells + multiple partitions
```

You can also use multiple resolutions.

```text
S2 Level 10
S2 Level 12
S2 Level 14
```

The query planner selects an appropriate level.

---

# 17. Handling large-radius searches

Suppose:

```text
radius = 100 km
```

Do not query one enormous partition.

Instead:

```text
100 km circle
       │
       ▼
Covering cells
       │
 ┌─────┼─────┐
 ▼     ▼     ▼
 C1    C2    C3
 │     │     │
 ▼     ▼     ▼
Candidates
       │
       ▼
Merge
       │
       ▼
Distance filter
       │
       ▼
Top K
```

Use parallel queries where appropriate.

---

# 18. Distributed database strategy

We need to distribute geographic data.

A natural partition key is:

```text
S2CellID
```

But there is a major issue:

> Some geographic cells can become extremely hot.

For example:

```text
Times Square
Airport
Downtown Manhattan
Major stadium
```

Millions of queries can hit the same cell.

---

# 19. Hot partition mitigation

Use:

```text
S2CellID + shard bucket
```

For example:

```text
Cell123#0
Cell123#1
Cell123#2
...
Cell123#N
```

The bucket can be determined using:

```text
hash(placeId) % N
```

Then searches fan out to the N buckets and merge the results.

However, don't blindly shard every cell.

Use **adaptive sharding**:

```text
Normal cell
    ↓
1 shard

Hot cell
    ↓
N shards
```

This is an excellent scalability point to mention in an interview.

---

# 20. Caching strategy

Nearby search has high read traffic, so caching is important.

Cache key:

```text
nearby:
cellId:
radius:
category:
filters
```

Example:

```text
nearby:89c25:5km:restaurant
```

But exact latitude/longitude caching can have poor hit rates.

Instead:

```text
lat/lon
   ↓
Normalize to geo cell
   ↓
Use cell as cache key
```

Nearby users in the same geographic area can share cached results.

---

# 21. Cache architecture

```text
                  ┌──────────────┐
Request ─────────►│ Redis Cache  │
                  └──────┬───────┘
                         │
                 Cache miss
                         │
                         ▼
                ┌────────────────┐
                │ Geo Search     │
                │ Index          │
                └────────────────┘
```

Use TTLs such as:

```text
30 sec – several minutes
```

depending on freshness requirements.

For static businesses, TTL can be longer.

For dynamic availability, use a separate low-latency data path.

---

# 22. Write architecture

A clean design separates the **source of truth** from the search index.

```text
Client/Admin
     │
     ▼
Place Service
     │
     ▼
Primary Database
     │
     │ CDC / Outbox
     ▼
Kafka
     │
     ▼
Indexing Service
     │
     ▼
Geo Search Index
```

Why?

Because the search index is derived data.

The database remains authoritative.

---

# 23. Why Kafka?

Kafka provides:

- Durable event storage
- Asynchronous indexing
- Backpressure
- Horizontal consumers
- Replay capability
- Decoupling between write and search systems

Example event:

```json
{
  "eventType": "PLACE_UPDATED",
  "placeId": "p123",
  "latitude": 47.61,
  "longitude": -122.20,
  "version": 42
}
```

The indexer consumes the event and updates the spatial index.

---

# 24. Handling location changes

Suppose:

```text
Place P123

Old cell = A
New cell = B
```

The indexer must:

```text
DELETE P123 from A
INSERT P123 into B
```

This must be idempotent.

Use a monotonically increasing version:

```text
version = 42
```

If event version 41 arrives after version 42, ignore it.

This prevents stale events from overwriting newer data.

---

# 25. Consistency model

For normal places:

```text
Primary DB
    ↓
Kafka
    ↓
Search Index
```

There may be a few seconds of delay.

Therefore the search index is:

> **Eventually consistent.**

This is usually acceptable for restaurant/store discovery.

For strict requirements, we can read authoritative data for specific fields.

---

# 26. Multi-region architecture

For global scale:

```text
                    Global DNS
                       │
          ┌────────────┴────────────┐
          ▼                         ▼
     US Region                  EU Region
          │                         │
    ┌─────┴─────┐             ┌─────┴─────┐
    │ API       │             │ API       │
    │ Services  │             │ Services  │
    └─────┬─────┘             └─────┬─────┘
          │                         │
    Geo Index                   Geo Index
          │                         │
       Cache                     Cache
```

Route users to the nearest healthy region.

Geographic data can be partitioned by region.

Example:

```text
North America → US region
Europe        → EU region
Asia          → APAC region
```

---

# 27. Why geographic partitioning works well

Most proximity queries are local.

A user in Seattle generally searches for:

```text
Seattle
Bellevue
Redmond
```

not:

```text
Tokyo
London
Sydney
```

Therefore geographic partitioning provides:

- Lower latency
- Smaller indexes
- Better cache locality
- Lower cross-region traffic

---

# 28. Failure handling

## Cache failure

If Redis fails:

```text
Request
  ↓
Geo Search Index
```

The service continues working, with higher latency.

## Search index failure

Use replicas.

```text
Primary index
     │
     ├── Replica 1
     └── Replica 2
```

## Kafka failure

Kafka replication and durable storage allow consumers to resume.

## Region failure

Global traffic manager routes traffic to another healthy region.

---

# 29. Pagination

Do not use:

```text
OFFSET 100000
```

for large result sets.

It becomes expensive.

Prefer cursor-based pagination.

Cursor could contain:

```text
distance
placeId
cell/version
```

Example:

```text
cursor = base64(
    lastDistance,
    lastPlaceId
)
```

Then continue from that position.

---

# 30. Sorting

Possible ranking strategies:

### Nearest

```text
score = distance
```

### Business ranking

```text
score =
    distanceWeight
  + ratingWeight
  + popularityWeight
```

### Personalized

```text
score =
    distance
  + userPreference
  + popularity
  + businessQuality
```

Keep **candidate retrieval** separate from **ranking**.

```text
Geo index
    ↓
Candidate generation
    ↓
Ranking service
    ↓
Top K
```

---

# 31. Candidate over-fetching

Suppose the API needs:

```text
20 results
```

Don't necessarily retrieve exactly 20 candidates.

Retrieve:

```text
K = 100
```

Then:

```text
100 candidates
     ↓
filters
     ↓
ranking
     ↓
20 results
```

This avoids returning too few results after filtering.

---

# 32. Dynamic vs static data

This distinction is very important.

## Static/semi-static

Examples:

- Restaurant coordinates
- Store address
- Rating
- Category

Use:

```text
Database + Search Index + Cache
```

## Dynamic

Examples:

- Available drivers
- EV charging availability
- Delivery capacity

Use:

```text
Redis / in-memory geo index
```

or a specialized real-time location system.

Don't force both workloads into one database.

---

# 33. Real-time driver extension

For a ride-sharing/delivery system:

```text
Driver
  │
  │ GPS update
  ▼
Location Service
  │
  ▼
Redis Geo Index
  │
  ▼
Proximity Service
  │
  ▼
Nearby drivers
```

Driver locations might update every few seconds.

A relational database would be a poor choice for constantly rewriting millions of driver coordinates.

A Redis-style geo index or specialized in-memory spatial store is more appropriate.

---

# 34. API rate limiting

At the gateway:

```text
Client
  ↓
Rate Limiter
  ↓
Proximity API
```

Rate limit based on:

```text
userId
API key
IP
tenant
```

Example:

```text
100 requests/sec/user
```

Use a distributed token bucket or leaky bucket.

---

# 35. Security

The service should provide:

- OAuth2/OIDC authentication
- JWT validation
- Authorization
- Rate limiting
- Input validation
- TLS
- Audit logging

Validate:

```text
latitude ∈ [-90, 90]
longitude ∈ [-180, 180]
radius > 0
radius <= configured maximum
```

Prevent abusive queries such as:

```text
radius = 10,000 km
```

unless explicitly supported.

---

# 36. Observability

Track:

### Golden signals

```text
Latency
Traffic
Errors
Saturation
```

### Important metrics

```text
search_qps
search_p50
search_p95
search_p99

cache_hit_rate

candidate_count
results_count

geo_index_latency
db_latency

kafka_consumer_lag

hot_cell_rate

index_freshness_lag
```

A particularly useful metric:

```text
candidate_count / returned_count
```

If this ratio becomes very high, the spatial partitioning or filtering strategy needs improvement.

---

# 37. Monitoring index freshness

Because indexing is asynchronous:

```text
DB update
    ↓
Kafka
    ↓
Indexer
    ↓
Search Index
```

Measure:

```text
indexFreshnessLag =
searchIndexTimestamp - sourceTimestamp
```

Set an SLO, for example:

```text
99% of updates searchable within 10 seconds
```

---

# 38. End-to-end architecture

```text
                         ┌─────────────────┐
                         │ Mobile / Web    │
                         └────────┬────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │ Global LB / DNS │
                         └────────┬────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │ API Gateway     │
                         │ Auth + RateLimit│
                         └────────┬────────┘
                                  │
                                  ▼
                     ┌─────────────────────────┐
                     │ Proximity Service       │
                     │                         │
                     │ Query Planner            │
                     │ Cell Covering            │
                     │ Candidate Merge          │
                     │ Distance Calculation     │
                     │ Ranking                  │
                     └───────────┬─────────────┘
                                 │
                  ┌──────────────┴──────────────┐
                  │                             │
                  ▼                             ▼
          ┌──────────────┐              ┌────────────────┐
          │ Redis Cache  │              │ Geo Search     │
          │              │              │ Index          │
          └──────────────┘              └───────┬────────┘
                                                 │
                                                 ▼
                                        ┌────────────────┐
                                        │ Place DB       │
                                        │ Source of Truth│
                                        └───────┬────────┘
                                                │
                                               CDC
                                                │
                                                ▼
                                         ┌────────────┐
                                         │ Kafka      │
                                         └─────┬──────┘
                                               │
                                               ▼
                                         ┌────────────┐
                                         │ Indexers   │
                                         └─────┬──────┘
                                               │
                                               ▼
                                         Geo Search
```

---

# 39. Key design trade-offs

## Geohash vs S2

| | Geohash | S2 |
|---|---|---|
| Simple | Excellent | Good |
| Hierarchical | Yes | Excellent |
| Global geometry | Good | Excellent |
| Boundary behavior | Needs care | Better |
| Interview simplicity | Excellent | Good |

Either is acceptable.

The important thing is explaining **why spatial indexing is needed**.

---

# 40. SQL vs Search Engine

### PostgreSQL + PostGIS

Excellent when:

- Dataset is moderate
- Strong relational consistency is important
- Query complexity is manageable

### Elasticsearch/OpenSearch

Excellent when:

- Search traffic is very high
- Geo + text + filtering are required
- Horizontal scaling is important

### Distributed KV + custom geo index

Excellent when:

- Extremely high scale
- Predictable access pattern
- Custom partitioning is required

A strong interview answer does not claim one database is universally best.

---

# 41. Important bottlenecks

### Bottleneck 1: Hot geographic cells

Solution:

```text
Adaptive sharding
+
cache
+
replicas
```

### Bottleneck 2: Large-radius queries

Solution:

```text
Hierarchical cells
+
bounded radius
+
parallel fan-out
+
candidate limits
```

### Bottleneck 3: Too many candidates

Solution:

```text
Better cell resolution
+
category filtering
+
secondary indexes
+
candidate cap
```

### Bottleneck 4: High update rate

Solution:

```text
Kafka
+
batch indexing
+
partitioned consumers
```

### Bottleneck 5: Cache stampede

Solution:

```text
Request coalescing
+
TTL jitter
+
stale-while-revalidate
```

---

# 42. Interview-level optimization: request coalescing

Imagine 10,000 users request the same downtown search simultaneously.

Without protection:

```text
10,000 requests
      ↓
10,000 cache misses
      ↓
10,000 search queries
```

With request coalescing:

```text
10,000 requests
      ↓
Redis miss
      ↓
ONE search query
      ↓
Populate cache
      ↓
10,000 responses
```

This protects the search cluster during traffic spikes.

---

# 43. Interview-level optimization: precompute popular areas

For extremely popular locations:

```text
Downtown Seattle
Airport
Stadium
Shopping mall
```

Precompute:

```text
top restaurants
top stores
top charging stations
```

and keep them in cache.

This changes the workload from:

```text
expensive geo search
```

to:

```text
cache lookup
```

---

# 44. Correctness issue: cell boundaries

A common interview trap:

> "If I only search the user's cell, will I always find all nearby places?"

No.

A nearby place can be located in a neighboring cell.

Therefore:

```text
Query cell
+
neighboring cells
```

or, more generally:

```text
Compute a complete geographic covering
```

for the requested radius.

This is one of the most important details in the design.

---

# 45. Another correctness issue: distance calculation

Don't assume:

```text
same cell = nearby
```

A cell is only a candidate partition.

Final filtering must use exact geographic distance.

```text
Spatial index
      ↓
Candidate
      ↓
Exact distance
      ↓
Within radius?
      ↓
YES → result
NO  → discard
```

---

# 46. Latency budget

For a 200 ms p95 target:

```text
Gateway                 10 ms
Authentication           5 ms
Cache lookup             5 ms
Geo query               50 ms
Candidate merge         20 ms
Distance calculation    10 ms
Ranking                 30 ms
Network overhead        20 ms
Buffer                  50 ms
-----------------------------
Total                  200 ms
```

This is an example budget, not a fixed production number.

Parallelize independent cell queries.

---

# 47. Failure isolation

Avoid a single global search cluster.

Use:

```text
Region
   ↓
Multiple shards
   ↓
Multiple replicas
```

A failure in one geographic partition should not take down the entire service.

For multi-cell searches, enforce:

```text
timeout
partial-result policy
```

Example:

```text
Query 20 cells

18 succeed
2 timeout

Return results from 18 cells
```

if the product requirement allows partial results.

---

# 48. What I would say in the interview

A concise 5-minute architecture explanation:

> "I would build the service around a spatial index rather than scanning the place database. Every place has latitude/longitude and is mapped to a hierarchical geographic cell such as an S2 cell. The search request is converted into a covering of cells for the requested radius. We query those cells in parallel, retrieve candidates, calculate exact geographic distance, apply filters and ranking, and return the top K results.
>
> The source of truth is a durable database. Changes are published through Kafka using CDC or an outbox pattern, and asynchronous indexers update the geo-search index. Redis caches popular nearby queries, with cell-based cache keys and request coalescing to protect the backend.
>
> At large scale, geographic data is partitioned by region and cell. Hot cells are adaptively sharded. We use replicas for availability and route users to the nearest healthy region. The search index is eventually consistent, with an explicit freshness SLO.
>
> For real-time use cases such as nearby drivers, I would use a separate in-memory location index because those coordinates change every few seconds. I would not mix that high-frequency workload with relatively static business-location data."

---

# 49. Likely follow-up questions

## Q1. Why can't we query the database directly?

Because at 100K QPS and 100M places, scanning or repeatedly performing broad geographic queries doesn't scale economically.

Use a spatial index.

---

## Q2. Why S2/geohash?

Because they transform 2D geographic proximity into manageable partitions that can be distributed and queried efficiently.

---

## Q3. What happens if a query crosses multiple cells?

Fan out to all cells covering the requested radius, query them in parallel, merge candidates, calculate exact distances, and return top K.

---

## Q4. What happens when one cell becomes extremely hot?

Use:

- Cache
- Replicas
- Adaptive shard buckets
- Request coalescing

---

## Q5. What if a place moves?

Update:

```text
old cell → delete
new cell → insert
```

Use versioned/idempotent events.

---

## Q6. How do you guarantee consistency?

The primary DB is authoritative. The search index is eventually consistent.

For most proximity discovery use cases, this is acceptable.

---

## Q7. How would you support real-time drivers?

Use a dedicated location service with an in-memory geo index such as Redis GEO or another specialized real-time spatial store.

---

## Q8. How do you handle pagination?

Use cursor-based pagination rather than large OFFSET values.

---

## Q9. What if Redis goes down?

Fall back to the geo-search index. Latency increases, but availability remains.

---

## Q10. What if the search index goes down?

Use replicated indexes and fail over to healthy replicas/regions.

---

# 50. Final design summary

The core architecture is:

```text
             ┌─────────────────────┐
             │       Client        │
             └──────────┬──────────┘
                        │
                        ▼
             ┌─────────────────────┐
             │ API Gateway / LB    │
             └──────────┬──────────┘
                        │
                        ▼
             ┌─────────────────────┐
             │ Proximity Service   │
             └───────┬───────┬─────┘
                     │       │
                Cache│       │Geo Query
                     ▼       ▼
                 ┌─────┐  ┌──────────────┐
                 │Redis│  │ Geo Index    │
                 └─────┘  └──────┬───────┘
                                  │
                                  ▼
                           ┌─────────────┐
                           │ Place DB    │
                           └──────┬──────┘
                                  │
                                  ▼
                              ┌───────┐
                              │ Kafka │
                              └───┬───┘
                                  │
                                  ▼
                             ┌─────────┐
                             │Indexer  │
                             └────┬────┘
                                  │
                                  ▼
                              Geo Index
```

## The five points to emphasize

1. **Spatial indexing** — S2/geohash prevents full-table scans.
2. **Candidate + exact distance** — cell lookup is only the first stage.
3. **Distributed partitioning** — shard by geography and mitigate hot cells.
4. **Async indexing** — DB → Kafka → index keeps writes reliable and scalable.
5. **Caching + multi-region** — required for low latency and high availability.

---

# 51. Senior/Staff-level answer checklist

Before finishing, make sure you discussed:

- [x] Requirements
- [x] Scale estimation
- [x] API
- [x] Data model
- [x] Spatial indexing
- [x] Radius search
- [x] Exact distance calculation
- [x] Distributed storage
- [x] Hot partitions
- [x] Cache
- [x] Kafka/CDC
- [x] Eventual consistency
- [x] Pagination
- [x] Ranking
- [x] Multi-region
- [x] Failure handling
- [x] Observability
- [x] Security
- [x] Real-time location extension

## The key mental model

Remember this sequence:

```text
                    PROXIMITY SEARCH

(lat, lon, radius)
        │
        ▼
   Spatial cells
        │
        ▼
   Candidate set
        │
        ▼
 Exact geo distance
        │
        ▼
     Filters
        │
        ▼
     Ranking
        │
        ▼
      Top K
```

If you can clearly explain this flow, plus **hot-cell handling, asynchronous indexing, caching, and multi-region architecture**, you have the core of a strong Senior/Staff-level proximity-service system design answer.
