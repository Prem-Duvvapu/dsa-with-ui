public class Solution {
    public int minDistance(String word1, String word2) {
        Integer[][] memo = new Integer[word1.length() + 1][word2.length() + 1];
        // @a start
        int answer = edit(word1, word2, word1.length(), word2.length(), memo);
        // @a done
        return answer;
    }

    private int edit(String word1, String word2, int i, int j, Integer[][] memo) {
        // @a enter
        if (memo[i][j] != null) {
            // @a hit
            return memo[i][j];
        }
        if (i == 0 || j == 0) {
            // @a base
            return memo[i][j] = i == 0 ? j : i;
        }
        int answer;
        // @a branch
        if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
            answer = edit(word1, word2, i - 1, j - 1, memo);
        } else {
            int replace = edit(word1, word2, i - 1, j - 1, memo);
            int delete = edit(word1, word2, i - 1, j, memo);
            int insert = edit(word1, word2, i, j - 1, memo);
            answer = 1 + Math.min(replace, Math.min(delete, insert));
        }
        // @a combine
        return memo[i][j] = answer;
    }
}
