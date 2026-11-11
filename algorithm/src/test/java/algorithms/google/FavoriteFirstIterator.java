package algorithms.google;
/***
 * Given a set of photos ids (inclusive of favourite Ids), and favourite ids () (No duplicates in photos and favourites)
 * Write a **iterator** that returns favourite photos ids then photos ids (in the given order),
 * without any duplicate.
 * Input:
 * Photos: [p10,p2,p3,p4,p5,p6,p7,p8,....]
 * Favourite: [p8,p4,p10]
 * Output:
 * [p8,p4,p10,p2,p3,p5,p6,p7,....]
 * Second Part: If Favourite and photos is given in sorted order, how would you optimize,
 */

import java.util.*;

public class FavoriteFirstIterator implements Iterator<String> {
    private final Iterator<String> favoriteIter;
    private final Iterator<String> photoIter;
    private final Set<String> seen;

    private String nextElement;
    private boolean hasNextChecked = false;

    public FavoriteFirstIterator(List<String> photos, List<String> favorites) {
        this.favoriteIter = favorites.iterator();
        this.photoIter = photos.iterator();
        this.seen = new HashSet<>();
    }

    @Override
    public boolean hasNext() {
        if (hasNextChecked) {
            return nextElement != null;
        }

        hasNextChecked = true;

        // 1. First, yield all unseen favorites
        while (favoriteIter.hasNext()) {
            String fav = favoriteIter.next();
            if (seen.add(fav)) { // returns true if element was not already in the set
                nextElement = fav;
                return true;
            }
        }

        // 2. Then, yield remaining photos that weren't in favorites
        while (photoIter.hasNext()) {
            String photo = photoIter.next();
            if (seen.add(photo)) {
                nextElement = photo;
                return true;
            }
        }

        nextElement = null;
        return false;
    }

    @Override
    public String next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        hasNextChecked = false; // Reset for the next call to hasNext()
        return nextElement;
    }

    // Optional: remove() can be unsupported or implemented if needed
    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
}