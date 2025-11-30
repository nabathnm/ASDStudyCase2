import java.util.Scanner;
import java.util.Vector;

class Node {
    String tag;
    String id;
    Vector<Object> children;
    Node parent;

    Node(String tag, String id) {
        this.tag = tag;
        this.id = id;
        this.children = new Vector<>();
    }

    void add(Object child) {
        if (child instanceof Node) {
            ((Node) child).parent = this;
        }
        children.add(child);
    }

    void remove(Object child) {
        children.remove(child);
        if (child instanceof Node) {
            ((Node) child).parent = null;
        }
    }
}

class Tree {
    Node root;
    Vector<String> simpanId;
    Vector<Node> simpanNode;
    StringBuilder simpanOutput;

    Tree() {
        root = new Node("html", "html");
        simpanId = new Vector<>();
        simpanNode = new Vector<>();
        insertId("html", root);
        simpanOutput = new StringBuilder();
    }

    boolean isEmptyId(String id) {
        return getId(id) != null;
    }

    void insertId(String id, Node node) {
        simpanId.add(id);
        simpanNode.add(node);
    }

    void deleteId(String id) {
        for (int i = 0; i < simpanId.size(); i++) {
            if (simpanId.get(i).equals(id)) {
                simpanId.remove(i);
                simpanNode.remove(i);
                return;
            }
        }
    }

    Node getId(String id) {
        for (int i = 0; i < simpanId.size(); i++) {
            if (simpanId.get(i).equals(id)) return simpanNode.get(i);
        }
        return null;
    }

    void sortingById(Vector<Node> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (list.get(j).id.compareTo(list.get(j + 1).id) > 0) {
                    Node temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    Vector<Node> findSelector(String selector) {
        Vector<Node> result = new Vector<>();

        if (selector.startsWith("#")) {
            String id = selector.substring(1);
            Node found = getId(id);
            if (found != null) result.add(found);
            return result;
        }
        return findTag(root, selector);
    }

    Vector<Node> findTag(Node node, String tag) {
        Vector<Node> result = new Vector<>();
        if (node.tag.equals(tag)) result.add(node);
        for (int i = 0; i < node.children.size(); i++) {
            Object child = node.children.get(i);
            if (child instanceof Node) result.addAll(findTag((Node) child, tag));
        }
        return result;
    }

    void insertElement(String selector, String childTag, String childId) {
        Vector<Node> parents = findSelector(selector);

        if (parents.isEmpty()) {
            simpanOutput.append("tidak ditemukan " + selector + "\n");
            return;
        }

        if (parents.size() == 1) {
            Node parent = parents.get(0);

            if (isEmptyId(childId)) {
                simpanOutput.append(childId + " sudah ada\n");
                return;
            }

            Node newNode = new Node(childTag, childId);
            parent.add(newNode);
            insertId(childId, newNode);
            simpanOutput.append("tambah <" + childTag + " id=\"" + childId + "\"> pada " + parent.id + "\n");
            return;
        }

        sortingById(parents);
        int index = 1;

        for (int i = 0; i < parents.size(); i++) {
            Node parent = parents.get(i);
            String newId = childId + index;
            if (isEmptyId(newId)) {
                simpanOutput.append(newId + " sudah ada\n");
            } else {
                Node newNode = new Node(childTag, newId);
                parent.add(newNode);
                insertId(newId, newNode);
                simpanOutput.append("tambah <" + childTag + " id=\"" + newId + "\"> pada " + parent.id + "\n");
            }
            index++;
        }
    }

    void insertText(String selector, String text) {
        Vector<Node> parents = findSelector(selector);

        if (parents.isEmpty()) {
            simpanOutput.append("tidak ditemukan " + selector + "\n");
            return;
        }

        sortingById(parents);
        for (int i = 0; i < parents.size(); i++) {
            Node parent = parents.get(i);
            parent.add(text);
            simpanOutput.append("tambah teks \"" + text + "\" pada " + parent.id + "\n");
        }
    }

    void deleteElement(String selector) {
        Vector<Node> elements = findSelector(selector);

        if (elements.isEmpty()) {
            simpanOutput.append("tidak ditemukan " + selector + "\n");
            return;
        }

        for (int i = 0; i < elements.size(); i++) {
            Node element = elements.get(i);
            if (element == root) continue;
            deleteRecursive(element);
        }
    }

    void deleteRecursive(Node node) {
        Vector<Object> copy = new Vector<>(node.children);

        for (int i = 0; i < copy.size(); i++) {
            Object child = copy.get(i);
            if (child instanceof Node) deleteRecursive((Node) child);
        }

        simpanOutput.append("hapus " + node.id + "\n");
        if (node.parent != null) node.parent.remove(node);
        deleteId(node.id);
    }

    void printTree(String selector, int maxDepth) {
        Vector<Node> elements = findSelector(selector);

        if (elements.isEmpty()) {
            simpanOutput.append("tidak ditemukan " + selector + "\n");
            return;
        }

        sortingById(elements);
        for (int i = 0; i < elements.size(); i++) {
            printNode(elements.get(i), 0, maxDepth);
        }
    }

    void printNode(Node node, int depth, int maxDepth) {
        String distance = "";
        for (int i = 0; i < depth; i++) distance += "---";

        simpanOutput.append(distance + "<" + node.tag + " id=\"" + node.id + "\">");

        if (depth >= maxDepth) {
            simpanOutput.append("\n" + distance + "</" + node.tag + ">\n");
            return;
        }

        boolean checkElement = false, checkText = false;

        for (int i = 0; i < node.children.size(); i++) {
            Object c = node.children.get(i);
            if (c instanceof Node) checkElement = true;
            else checkText = true;
        }

        if (!checkElement && !checkText) {
            simpanOutput.append("\n" + distance + "</" + node.tag + ">\n");
            return;
        }

        if (!checkElement && checkText) {
            for (int i = 0; i < node.children.size(); i++) {
                Object c = node.children.get(i);
                simpanOutput.append(c.toString());
            }
            simpanOutput.append("</" + node.tag + ">\n");
            return;
        }

        simpanOutput.append("\n");

        for (int i = 0; i < node.children.size(); i++) {
            Object c = node.children.get(i);
            if (c instanceof Node) {
                printNode((Node) c, depth + 1, maxDepth);
            } else {
                String childdistance = "";
                for (int j = 0; j <= depth; j++) childdistance += "---";
                simpanOutput.append(childdistance + c.toString() + "\n");
            }
        }
        simpanOutput.append(distance + "</" + node.tag + ">\n");
    }

    void findElement(String selector) {
        Vector<Node> elements = findSelector(selector);

        if (elements.isEmpty()) {
            simpanOutput.append("tidak ditemukan " + selector + "\n");
            return;
        }

        for (int i = 0; i < elements.size(); i++) {
            Node element = elements.get(i);
            Vector<Node> path = getSortingElement(element);
            printSortingElement(path);
        }
    }

    Vector<Node> getSortingElement(Node node) {
        Vector<Node> path = new Vector<>();
        Node current = node;
        while (current != null) {
            path.add(0, current);
            current = current.parent;
        }
        return path;
    }

    void printSortingElement(Vector<Node> path) {
        for (int i = 0; i < path.size(); i++) {
            Node node = path.get(i);
            String distance = "";
            for (int j = 0; j < i; j++) distance += "---";

            if (i == path.size() - 1)
                simpanOutput.append(distance + "<" + node.tag + " id=\"" + node.id + "\"></" + node.tag + ">\n");
            else
                simpanOutput.append(distance + "<" + node.tag + " id=\"" + node.id + "\">\n");
        }

        for (int i = path.size() - 2; i >= 0; i--) {
            String distance = "";
            for (int j = 0; j < i; j++) distance += "---";
            simpanOutput.append(distance + "</" + path.get(i).tag + ">\n");
        }
    }

    void countChildren(String selector) {
        Vector<Node> elements = findSelector(selector);

        if (elements.isEmpty()) {
            simpanOutput.append("tidak ditemukan " + selector + "\n");
            return;
        }

        for (int i = 0; i < elements.size(); i++) {
            Node element = elements.get(i);
            int count = countChildrenRecursive(element);
            simpanOutput.append(count + "\n");
        }
    }

    int countChildrenRecursive(Node node) {
        int count = 0;
        for (int i = 0; i < node.children.size(); i++) {
            Object c = node.children.get(i);
            if (c instanceof Node) {
                count++;
                count += countChildrenRecursive((Node) c);
            }
        }
        return count;
    }

    String getsimpanOutput() {
        return simpanOutput.toString();
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Tree doc = new Tree();

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(";", 4);
            String op = parts[0];

            switch (op) {
                case "ADD":
                    if (parts.length >= 2 && parts[1].equals("TEXT")) {
                        if (parts.length == 4) doc.insertText(parts[2], parts[3]);
                    } else if (parts.length == 4) {
                        doc.insertElement(parts[1], parts[2], parts[3]);
                    }
                    break;

                case "DELETE":
                    if (parts.length >= 2) doc.deleteElement(parts[1]);
                    break;

                case "PRINT":
                    if (parts.length >= 3) doc.printTree(parts[1], Integer.parseInt(parts[2]));
                    break;

                case "SEARCH":
                    if (parts.length >= 2) doc.findElement(parts[1]);
                    break;

                case "CHILDREN_COUNT":
                    if (parts.length >= 2) doc.countChildren(parts[1]);
                    break;
            }
        }

        sc.close();
        System.out.print(doc.getsimpanOutput());
    }
}