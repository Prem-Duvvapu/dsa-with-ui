public class Solution {
    public long solve(String source, String target) {
        Long[][] memo = new Long[source.length() + 1][target.length() + 1];
        // @a start
        long answer = ways(source, target, source.length(), target.length(), memo);
        // @a done
        return answer;
    }

    private long ways(String source, String target, int i, int j, Long[][] memo) {
        // @a enter
        if (memo[i][j] != null) {
            // @a hit
            return memo[i][j];
        }
        if (j == 0 || i == 0) {
            // @a base
            return memo[i][j] = j == 0 ? 1L : 0L;
        }
        // @a branch
        long skip = ways(source, target, i - 1, j, memo);
        long take = source.charAt(i - 1) == target.charAt(j - 1)
                ? ways(source, target, i - 1, j - 1, memo) : 0L;
        // @a combine
        return memo[i][j] = skip + take;
    }
}
