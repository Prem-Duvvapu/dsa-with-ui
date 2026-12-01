public class Solution {
    public int minDistance(String word1, String word2) {
        // @a start
        int answer = edit(word1, word2, word1.length(), word2.length());
        // @a done
        return answer;
    }

    private int edit(String word1, String word2, int i, int j) {
        // @a enter
        if (i == 0 || j == 0) {
            // @a base
            return i == 0 ? j : i;
        }
        int answer;
        // @a branch
        if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
            answer = edit(word1, word2, i - 1, j - 1);
        } else {
            int replace = edit(word1, word2, i - 1, j - 1);
            int delete = edit(word1, word2, i - 1, j);
            int insert = edit(word1, word2, i, j - 1);
            answer = 1 + Math.min(replace, Math.min(delete, insert));
        }
        // @a combine
        return answer;
    }
}
