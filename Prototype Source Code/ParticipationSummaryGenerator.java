package tp3;

import entityClasses.Post;
import entityClasses.Reply;

import java.time.LocalDateTime;
import java.util.*;

/**
 * This class builds the weekly participation summary.
 * It uses Post and Reply from TP2 and counts how many
 * different classmates each student answered.
 */
public class ParticipationSummaryGenerator {

    private int neededDistinct;

    /**
     * @param neededDistinct how many classmates a student
     *                       must answer to meet the rule
     */
    public ParticipationSummaryGenerator(int neededDistinct) {
        this.neededDistinct = neededDistinct;
    }

    /**
     * Goes through all replies and builds a map:
     *    answerer -> set of classmates they answered
     *
     * Only replies in the date range are counted.
     */
    public Map<String, Set<String>> buildAnswerMap(
            List<Post> posts,
            List<Reply> replies,
            LocalDateTime start,
            LocalDateTime end
    ) {

        // link postId to post's author
        Map<String, String> postOwners = new HashMap<>();
        for (Post p : posts) {
            if (!p.isDeleted()) {
                postOwners.put(p.getPostId(), p.getAuthorUsername());
            }
        }

        Map<String, Set<String>> answerMap = new HashMap<>();

        for (Reply r : replies) {

            // ignore deleted replies
            if (r.isDeleted()) continue;

            LocalDateTime t = r.getCreatedAt();

            // check date range
            if (start != null && t.isBefore(start)) continue;
            if (end != null && t.isAfter(end)) continue;

            String answerer = r.getAuthorUsername();
            String asker = postOwners.get(r.getPostId());

            if (asker == null) continue;

            // ignore answering yourself
            if (answerer.equalsIgnoreCase(asker)) continue;

            // add the asker to this student's set
            answerMap.computeIfAbsent(answerer, a -> new HashSet<>()).add(asker);
        }

        return answerMap;
    }

    /**
     * Turns the answer map into final summary rows.
     */
    public Map<String, ParticipationRow> buildSummary(Map<String, Set<String>> answerMap) {
        Map<String, ParticipationRow> summary = new HashMap<>();

        for (String user : answerMap.keySet()) {
            int distinct = answerMap.get(user).size();
            boolean meets = distinct >= neededDistinct;

            ParticipationRow row = new ParticipationRow(user, distinct, meets);
            summary.put(user, row);
        }

        return summary;
    }

}
