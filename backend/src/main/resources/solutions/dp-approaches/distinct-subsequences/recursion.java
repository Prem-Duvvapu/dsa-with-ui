public class Solution {
    public long solve(String source, String target) {
        // @a start
        long answer = ways(source, target, source.length(), target.length());
        // @a done
        return answer;
    }

    private long ways(String source, String target, int i, int j) {
        // @a enter
        if (j == 0 || i == 0) {
            // @a base
            return j == 0 ? 1L : 0L;
        }
        // @a branch
        long skip = ways(source, target, i - 1, j);
        long take = source.charAt(i - 1) == target.charAt(j - 1)
                ? ways(source, target, i - 1, j - 1) : 0L;
        // @a combine
        return skip + take;
    }
}
