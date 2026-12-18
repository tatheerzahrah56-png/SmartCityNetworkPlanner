package smartcity;

import java.util.ArrayList;
import java.util.List;

public class CustomHashTable {
    private static class Entry {
        String key;
        int value;
        Entry next;
        Entry(String key, int value) { this.key = key; this.value = value; }
    }

    private final Entry[] buckets;
    private int size;
    private int collisions;

    public CustomHashTable(int capacity) {
        buckets = new Entry[Math.max(5, capacity)];
    }

    private int hash(String key) {
        int hash = 0;
        for (int i = 0; i < key.length(); i++)
            hash = (hash * 31 + key.charAt(i)) & 0x7fffffff;
        return hash % buckets.length;
    }

    public void put(String key, int value) {
        int index = hash(key);
        Entry current = buckets[index];
        if (current != null) collisions++;
        while (current != null) {
            if (current.key.equalsIgnoreCase(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }
        Entry entry = new Entry(key, value);
        entry.next = buckets[index];
        buckets[index] = entry;
        size++;
    }

    public Integer get(String key) {
        Entry current = buckets[hash(key)];
        while (current != null) {
            if (current.key.equalsIgnoreCase(key)) return current.value;
            current = current.next;
        }
        return null;
    }

    public boolean remove(String key) {
        int index = hash(key);
        Entry current = buckets[index], previous = null;
        while (current != null) {
            if (current.key.equalsIgnoreCase(key)) {
                if (previous == null) buckets[index] = current.next;
                else previous.next = current.next;
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public void display() {
        System.out.println("\n--- HASH TABLE (Separate Chaining) ---");
        for (int i = 0; i < buckets.length; i++) {
            System.out.print("Bucket " + i + ": ");
            Entry current = buckets[i];
            if (current == null) System.out.print("empty");
            while (current != null) {
                System.out.print("[" + current.key + " -> " + current.value + "]");
                if (current.next != null) System.out.print(" -> ");
                current = current.next;
            }
            System.out.println();
        }
        System.out.println("Collisions: " + collisions);
        System.out.printf("Load factor: %.2f%n", (double) size / buckets.length);
    }
}
