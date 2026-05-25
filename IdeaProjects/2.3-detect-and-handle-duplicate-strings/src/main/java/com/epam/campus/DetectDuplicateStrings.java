package com.epam.campus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DetectDuplicateStrings is a utility class responsible for detecting
 * duplicate string values from a provided list.
 * <p>
 * A string is considered a duplicate if it appears more than once
 * in the input list. The class encapsulates both the data (list of strings)
 * and the behavior (duplicate detection logic), adhering to
 * Object-Oriented Programming principles.
 * </p>
 */
public class DetectDuplicateStrings {

    /**
     * List of strings that may contain duplicate values.
     */
    private List<String> list;

    /**
     * Constructs a DetectDuplicateStrings instance with the specified list.
     *
     * @param list the list of strings to be analyzed for duplicates
     */
    public DetectDuplicateStrings(List<String> list) {
        setList(list);
    }

    /**
     * Returns the list of strings associated with this detector.
     *
     * @return the list of strings
     */
    public List<String> getList() {
        return list;
    }

    /**
     * Sets the list of strings to be analyzed.
     *
     * @param list the list of strings that may contain duplicates
     */
    public void setList(List<String> list) {
        this.list = list;
    }

    /**
     * Detects and returns all duplicate strings from the list.
     * <p>
     * This method counts the number of occurrences of each string
     * using a {@link HashMap}. Any string with a count greater than
     * one is considered a duplicate.
     * </p>
     *
     * @return a list containing duplicate strings; each duplicate
     *         appears only once in the result list
     *
     * @throws IllegalArgumentException if any string in the list is {@code null}
     */
    public List<String> detectDuplicateStrings() {

        Map<String, Integer> map = new HashMap<>();

        for (String s : list) {
            if (s == null) {
                throw new IllegalArgumentException("The input string is null");
            }
            map.put(s, map.getOrDefault(s, 0) + 1);
        }

        List<String> duplicates = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (entry.getValue() > 1) {
                duplicates.add(entry.getKey());
            }
        }

        return duplicates;
    }
}
/**
 * <h1>Internal Working of HashMap in Java</h1>
 *
 * <p>
 * A {@link java.util.HashMap} stores data in the form of key–value pairs and
 * uses hashing to provide fast insertion, retrieval, and removal operations.
 * Internally, it combines multiple data structures to balance performance,
 * memory efficiency, and security.
 * </p>
 *
 * <h2>Internal Data Structure</h2>
 * <p>
 * Internally, HashMap uses an array of buckets. Each bucket can store:
 * </p>
 * <ul>
 *   <li>A single entry</li>
 *   <li>A linked list of entries (to handle hash collisions)</li>
 *   <li>A red-black tree (Java 8 and later, for heavy collisions)</li>
 * </ul>
 *
 * <p>
 * Each entry is stored as a node containing:
 * </p>
 * <ul>
 *   <li>The hash of the key</li>
 *   <li>The key</li>
 *   <li>The value</li>
 *   <li>A reference to the next node (for chaining)</li>
 * </ul>
 *
 * <h2>How put(key, value) Works</h2>
 * <ol>
 *   <li>The key’s {@code hashCode()} method is called to compute a hash.</li>
 *   <li>Hash spreading is applied to mix high and low bits of the hash.</li>
 *   <li>The bucket index is calculated using the current table capacity.</li>
 *   <li>If the bucket is empty, the entry is inserted directly.</li>
 *   <li>If the bucket already contains entries, a collision occurs.</li>
 * </ol>
 *
 * <h2>Hash Spreading</h2>
 * <p>
 * HashMap applies a bit-mixing operation to the hash value to improve
 * distribution across buckets. This ensures that both higher and lower bits
 * of the hash influence the bucket index.
 * </p>
 *
 * <p>
 * Hash spreading reduces the probability of collisions but does not eliminate
 * them entirely.
 * </p>
 *
 * <h2>Collision Handling</h2>
 * <p>
 * A collision occurs when different keys map to the same bucket index.
 * HashMap resolves collisions using chaining.
 * </p>
 *
 * <h3>Before Java 8</h3>
 * <p>
 * Collisions were handled using a linked list. In worst-case scenarios,
 * lookup performance could degrade to {@code O(n)}.
 * </p>
 *
 * <h3>Java 8 and Later: Hybrid Approach</h3>
 * <p>
 * Java 8 introduced red-black trees to improve worst-case performance.
 * Collisions initially use linked lists, but when:
 * </p>
 * <ul>
 *   <li>The number of entries in a bucket exceeds 8</li>
 *   <li>The table capacity is at least 64</li>
 * </ul>
 *
 * <p>
 * The linked list is converted into a red-black tree. This process is called
 * <b>treeification</b>.
 * </p>
 *
 * <h2>Why Red-Black Trees Are Used</h2>
 * <p>
 * Red-black trees are self-balancing binary search trees that guarantee
 * {@code O(log n)} time complexity for search, insert, and delete operations.
 * They are used to:
 * </p>
 * <ul>
 *   <li>Prevent worst-case {@code O(n)} performance</li>
 *   <li>Protect against hash collision attacks</li>
 *   <li>Ensure predictable performance under heavy collisions</li>
 * </ul>
 *
 * <p>
 * Linked lists are still used for small buckets because they have lower memory
 * overhead and better performance for small data sets.
 * </p>
 *
 * <h2>equals() and hashCode() Contract</h2>
 * <p>
 * HashMap relies on both {@code hashCode()} and {@code equals()}:
 * </p>
 * <ul>
 *   <li>{@code hashCode()} determines the bucket</li>
 *   <li>{@code equals()} determines key equality within a bucket</li>
 * </ul>
 *
 * <p>
 * If two keys are equal according to {@code equals()}, they must return the same
 * {@code hashCode()}.
 * </p>
 *
 * <h2>How get(key) Works</h2>
 * <ol>
 *   <li>Compute the hash of the key</li>
 *   <li>Apply hash spreading</li>
 *   <li>Determine the bucket index</li>
 *   <li>Search the bucket (directly, via linked list, or via tree)</li>
 *   <li>Use {@code equals()} to locate the correct key</li>
 * </ol>
 *
 * <h2>Resizing (Rehashing)</h2>
 * <p>
 * HashMap resizes when the number of entries exceeds:
 * </p>
 * <pre>
 * capacity × loadFactor
 * </pre>
 *
 * <p>
 * By default:
 * </p>
 * <ul>
 *   <li>Initial capacity = 16</li>
 *   <li>Load factor = 0.75</li>
 * </ul>
 *
 * <p>
 * During resizing, the capacity doubles and all entries are rehashed and
 * redistributed across new buckets.
 * </p>
 *
 * <h2>Why Collisions Are Unavoidable</h2>
 * <p>
 * HashMap uses only a limited number of bits from the hash value to determine
 * the bucket index. Since the number of buckets is finite, different keys can
 * map to the same bucket.
 * </p>
 *
 * <h2>Why System.identityHashCode() Is Not Used</h2>
 * <p>
 * HashMap relies on logical equality rather than object identity.
 * {@code System.identityHashCode()} is based on memory identity and would break
 * duplicate key detection.
 * </p>
 *
 * <h2>Time Complexity</h2>
 * <table border="1">
 *   <tr><th>Operation</th><th>Average Case</th><th>Worst Case</th></tr>
 *   <tr><td>put</td><td>O(1)</td><td>O(log n)</td></tr>
 *   <tr><td>get</td><td>O(1)</td><td>O(log n)</td></tr>
 *   <tr><td>remove</td><td>O(1)</td><td>O(log n)</td></tr>
 * </table>
 *
 * <p>
 * Overall, HashMap achieves high performance by combining hashing, linked lists,
 * and red-black trees, while maintaining correctness through the
 * {@code hashCode()} and {@code equals()} contract.
 * </p>
 */
