package tp3;

import entityClasses.Post;
import entityClasses.Reply;

import org.junit.Test;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Tests for ParticipationSummaryGenerator.
 * These tests check the main rules for counting
 * distinct classmates answered.
 */
public class ParticipationSummaryGeneratorTest {

    @Test
    public void testNoReplies() {
        ParticipationSummaryGenerator gen = new ParticipationSummaryGenerator(3);

        List<Post> posts = new ArrayList<>();
        List<Reply> replies = new ArrayList<>();

        Post p = new Post("Alice", "Hello", "aaaaaaaaaa", "General");
        posts.add(p);

        Map<String, Set<String>> map = gen.buildAnswerMap(posts, replies, null, null);
        Map<String, ParticipationRow> summary = gen.buildSummary(map);

        // no replies means no students appear
        assertTrue(summary.isEmpty());
    }

    @Test
    public void testOneClassmateAnswered() {
        ParticipationSummaryGenerator gen = new ParticipationSummaryGenerator(3);

        Post p1 = new Post("Alice", "t1", "aaaaaaaaaa", "General");
        Post p2 = new Post("Alice", "t2", "aaaaaaaaaa", "General");

        List<Post> posts = Arrays.asList(p1, p2);

        Reply r1 = new Reply(p1.getPostId(), "Bob", "reply");
        Reply r2 = new Reply(p2.getPostId(), "Bob", "reply");

        List<Reply> replies = Arrays.asList(r1, r2);

        Map<String, Set<String>> map = gen.buildAnswerMap(posts, replies, null, null);
        Map<String, ParticipationRow> summary = gen.buildSummary(map);

        ParticipationRow row = summary.get("Bob");

        assertEquals(1, row.getDistinctClassmates());
        assertFalse(row.meetsRule());
    }

    @Test
    public void testThreeClassmates() {
        ParticipationSummaryGenerator gen = new ParticipationSummaryGenerator(3);

        Post pA = new Post("A", "t", "aaaaaaaaaa", "General");
        Post pB = new Post("B", "t", "aaaaaaaaaa", "General");
        Post pC = new Post("C", "t", "aaaaaaaaaa", "General");

        List<Post> posts = Arrays.asList(pA, pB, pC);

        Reply r1 = new Reply(pA.getPostId(), "Z", "text");
        Reply r2 = new Reply(pB.getPostId(), "Z", "text");
        Reply r3 = new Reply(pC.getPostId(), "Z", "text");

        List<Reply> replies = Arrays.asList(r1, r2, r3);

        Map<String, Set<String>> map = gen.buildAnswerMap(posts, replies, null, null);
        Map<String, ParticipationRow> summary = gen.buildSummary(map);

        ParticipationRow row = summary.get("Z");

        assertEquals(3, row.getDistinctClassmates());
        assertTrue(row.meetsRule());
    }

    @Test
    public void testDateFiltering() {
        ParticipationSummaryGenerator gen = new ParticipationSummaryGenerator(3);

        Post p = new Post("A", "t", "bbbbbbbbbb", "General");
        List<Post> posts = Arrays.asList(p);

        LocalDateTime now = LocalDateTime.now();

        Reply r1 = new Reply(p.getPostId(), "B", "text");
        r1.__setCreatedAt(now.minusDays(3)); // outside range

        Reply r2 = new Reply(p.getPostId(), "B", "text");
        r2.__setCreatedAt(now.minusHours(1)); // inside

        List<Reply> replies = Arrays.asList(r1, r2);

        LocalDateTime start = now.minusDays(1);
        LocalDateTime end = now.plusDays(1);

        Map<String, Set<String>> map = gen.buildAnswerMap(posts, replies, start, end);
        Map<String, ParticipationRow> summary = gen.buildSummary(map);

        ParticipationRow row = summary.get("B");

        assertEquals(1, row.getDistinctClassmates());
    }
}
