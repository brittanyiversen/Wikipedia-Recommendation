//----------------------------------------------------//
//----------Brittany Iversen | Project 1------------//

package org.example;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.function.Consumer;

//-----------------------------------------------------------//

public class Main {

    //-------Hash Table-------//

    public static class HTCount implements Serializable {
        public static final class Node {
            // key = the word
            // count = how many times the word appears
            // next = pointer to next entry in the linked list at the SAME array spot
            public String key;
            public int count;
            public Node next;
            public String name;
            Node(String k, int c, Node n) { key = k; count = c; next = n; }
        }
        // array starts at length 8 (power of 2), then doubles
        // each slot points to the FIRST node for that index
        private Node[] table = new Node[8];

        // how many DISTINCT words we’ve stored so far (not total tokens)
        private int size = 0;
        // when size hits this number, grow the array
        private int threshold = (int)(8 * 0.75f);

        // turn a word into an array index
        // use hashCode & (length-1) since length is a power of two
        private static int index(String key, int len) {
            int h = key.hashCode();
            return h & (len - 1);
        }

//        // doing it in addOne now...bye bye.
//        public boolean contains(String key) {
//            int i = index(key, table.length);
//            // walk the linked list at array position i
//            for (Node e = table[i]; e != null; e = e.next) {
//                if (key.equals(e.key)) return true;
//            }
//            return false;
//        }

        // add this word once
        // if we see it already, add to the count
        // if it’s new, insert a node at the FRONT of the list for that index
        // if we added a NEW distinct word and hit threshold then grow the table
        public void addOne(String key) {
            int i = index(key, table.length);
            for (Node e = table[i]; e != null; e = e.next) {
                if (key.equals(e.key)) { e.count += 1; return; } // already there, +1
            }
            // not found -> insert new node
            table[i] = new Node(key, 1, table[i]);
            if (++size >= threshold) resizeV2();
        }

        // how many times have we seen this word?
        // if not found, return 0
        public int getCount(String key) {
            int i = index(key, table.length);
            for (Node e = table[i]; e != null; e = e.next) {
                if (key.equals(e.key)) return e.count;
            }
            return 0;
        }

        // visit every (word,count) we’ve stored
        // loop over array slots, then walk each slot’s linked list
        public void forEach(Consumer<Node> visitor) {
            for (Node head : table)
                for (Node e = head; e != null; e = e.next)
                    visitor.accept(e);
        }

        // grow the array (double it) and re-place all nodes where they now belong
        // reuses the same Node objects just relinks them into the new array
        private void resizeV2() {
            Node[] oldTable = table;
            int newCapacity = oldTable.length << 1; // *2
            Node[] newTable = new Node[newCapacity];

            // move every node from old array into the correct spot in the new array
            for (Node head : oldTable) {
                Node e = head;
                while (e != null) {
                    Node next = e.next; // stash next before we relink
                    int j = (e.key.hashCode()) & (newCapacity - 1); // new index
                    e.next = newTable[j]; // insert at front in new array
                    newTable[j] = e;
                    e = next; // continue walking old list
                }
            }
            table = newTable;
            threshold = (int)(newCapacity * 0.75f); // new grow point
        }

        // save table
        // write how many entries, then each (key,count)
        private void writeObject(ObjectOutputStream s) throws Exception {
            s.defaultWriteObject();
            s.writeInt(size);
            forEach(n -> {
                try {
                    s.writeObject(n.key);
                    s.writeInt(n.count);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            });
        }

        // load table
        // read each (key,count) and link it into current array
        // grow as needed so lookups stay fast
        private void readObject(ObjectInputStream s) throws Exception {
            s.defaultReadObject();
            int n = s.readInt();
            for (int i = 0; i < n; ++i) {
                String k = (String) s.readObject();
                int c = s.readInt();
                int j = index(k, table.length);
                table[j] = new Node(k, c, table[j]); // link at front for index j
                size++;
                if (size >= threshold) resizeV2();
            }
        }
    }
}
