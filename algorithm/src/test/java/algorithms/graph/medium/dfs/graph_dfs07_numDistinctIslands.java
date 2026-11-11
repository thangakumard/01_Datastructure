package algorithms.graph.medium.dfs;

import java.util.HashSet;
import java.util.Set;

public class graph_dfs07_numDistinctIslands {
    private int rows = 0, cols = 0;
    public int numDistinctIslands(int[][] grid) {
        if(grid == null || grid.length == 0) return 0;

        rows = grid.length;
        cols = grid[0].length;
        Set<String> islands = new HashSet<>();

        for(int i=0; i < rows; i++){
            for(int j=0; j < cols; j++){
                if(grid[i][j] == 1){
                    StringBuilder sb = new StringBuilder();
                    dfs(grid, i, j, "S", sb);
                    islands.add(sb.toString());
                }
            }
        }

        return islands.size();
    }

    private void dfs(int[][] grid, int r, int c, String dir, StringBuilder sb){
        if(r < 0 || r >= rows || c < 0 || c >= cols || grid[r][c] != 1){
            return;
        }
        grid[r][c] = 0;
        sb.append(dir);
        dfs(grid, r-1, c, "U", sb);
        dfs(grid, r+1, c, "D", sb);
        dfs(grid, r, c-1, "L", sb);
        dfs(grid, r, c+1, "R", sb);
        sb.append('B');
    }
}
