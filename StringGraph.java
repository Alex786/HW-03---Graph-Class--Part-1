/*
 * CSCI 310 - Data Structures
 * HW 03 - Graph Class, Part 1
 * Alexander Brown
*/

import java.util.Arrays;

public class StringGraph extends Object implements Graph {
	protected String[] labels; // 1D array that stores the vertex labels.
	protected boolean[][] edgeMatrix; // 2D array that stores adjacencies between pairs of vertices.
	protected int numVertices; // Number of vertices in this graph (the "order" of this graph).
	protected int numEdges; // Number of edges in this graph (the "size" of this graph).
	protected int capacity; // Number of vertices that can be stored in this graph before the size of the labels and adjacency arrays needs to be increased.

	public StringGraph() {
		// Default constructor sets initial capacity to the value indicated by the constant value Graph.Default_Capacity. Note: This constructor calls the parameterized constructor that takes an initial capacity.
		this(DEFAULT_CAPACITY);
	}

	public StringGraph(int initCapacity) throws GraphException {
		// Parameterized constructor sets initial capacity to given capacity.
		// throws GraphException - if initialCapacity is < 1
		if (initCapacity < 1) {
			throw new GraphException("Initial capacity must be greater than 0.");
		}

		capacity = initCapacity;
		labels = new String[capacity];
		edgeMatrix = new boolean[capacity][capacity];
		numVertices = 0;
		numEdges = 0;
	}

	@Override public int numberOfVertices() {
		// Returns the number of vertices in this graph (the "order" of this graph).
		return numVertices;
	}

	@Override public int numberOfEdges() {
		// Returns the number of edges in this graph (the "size" of this graph).
		return numEdges;
	}

	@Override public int capacity() {
		// Returns the number of vertices that can be added to this graph before the array of vertices needs to be increased.
		return capacity;
	}

	@Override public void resize(int newCapacity) {
		// Returns the number of vertices that can be added to this graph before the array of vertices needs to be increased.
		if (newCapacity < numVertices) {
			throw new GraphException("New capacity cannot be less than current number of vertices");
		}
		increaseCapacity(newCapacity);
	}

	private void increaseCapacity(int biggerCapacity) {
		// Increases the the size of labels array and adjacency matrix and sets the capacity variable to biggerCapacity.
		String[] newLabels = new String[biggerCapacity];
		boolean[][] newEdgeMatrix = new boolean[biggerCapacity][biggerCapacity];
		
		// Copy existing vertices
		System.arraycopy(labels, 0, newLabels, 0, numVertices);
		
		// Copy existing edges
		for (int i = 0; i < numVertices; i++) {
			System.arraycopy(edgeMatrix[i], 0, newEdgeMatrix[i], 0, numVertices);
		}
		
		labels = newLabels;
		edgeMatrix = newEdgeMatrix;
		capacity = biggerCapacity;
	}

	private int getIndex(String vertex) {
		// Returns the index at which a vertex label is stored. Returns -1 if not found.
		for (int i = 0; i < numVertices; i++) {
			if (labels[i].equals(vertex)) {
				return i;
			}
		}
		return -1;
	}

	@Override public boolean vertexExists(String vertex) {
		// Determines if a vertex with the given label exists.
		if (getIndex(vertex) != -1) {
			return true;
		} else {
			return false;
		}
	}

	@Override public void addVertex(String newVertex) {
		// Adds a new vertex to this graph.
		if (newVertex == null) {
			throw new GraphException("Vertex cannot be null");
		}
		if (vertexExists(newVertex)) {
			throw new GraphException("Vertex already exists");
		}
		if (numVertices >= capacity) {
			increaseCapacity(capacity * 2);
		}
		
		labels[numVertices] = newVertex;
		numVertices++;
	}

	@Override public final void addVertices(String[] vertices) {
		// Adds one or more vertices to this graph.
		if (vertices == null) {
			throw new GraphException("Vertex array cannot be null");
		}
		for (String vertex : vertices) {
			addVertex(vertex);
		}
	}

	@Override public boolean edgeExists(String vertex1, String vertex2) {
		// Determines if an edge with the given end vertices exists.
		if (!vertexExists(vertex1) || !vertexExists(vertex2)) {
			throw new GraphException("Both vertices must exist in the graph");
		}
		
		int index1 = getIndex(vertex1);
		int index2 = getIndex(vertex2);
		
		if (index1 == -1 || index2 == -1) {
			return false;
		}
		
		return edgeMatrix[index1][index2];
	}

	@Override public void addEdge(String vertex1, String vertex2) {
		// Adds a new edge.
		if (!vertexExists(vertex1) || !vertexExists(vertex2)) {
			throw new GraphException("Both vertices must exist in the graph");
		}
		
		int index1 = getIndex(vertex1);
		int index2 = getIndex(vertex2);
		
		if (!edgeMatrix[index1][index2]) {
			edgeMatrix[index1][index2] = true;
			edgeMatrix[index2][index1] = true;
			numEdges++;
		}
	}

	@Override public final void addEdges(String[][] newEdges) {
		// Adds multiple edges. Each row i in the edges parameter represents the pair of vertices edges[i][0] and edges[i][1] for a new edge.
		if (newEdges == null) {
			throw new GraphException("Edge array cannot be null");
		}
		for (String[] edge : newEdges) {
			if (edge.length != 2) {
				throw new GraphException("Each edge must have exactly two vertices");
			}
			addEdge(edge[0], edge[1]);
		}
	}

	@Override public String[] getVertices() {
		// Creates and returns a new array of Strings containing the vertices of this graph. The length of the returned array equals the number of vertices. The order of the vertices is unspecified.
		String[] result = new String[numVertices];
		System.arraycopy(labels, 0, result, 0, numVertices);
		return result;
	}

	@Override public String[][] getEdges() {
		// Creates and returns a new 2D array of strings containing the edges of this graph. The size of the returned array is m x 2. In other words, there is one row for each edge. The order of the edges is unspecified and the order of the vertices in each edge is also unspecified. For example, a graph with the three edges {"A", "B"}, {"C", "A"}, and {"F", "D"} may return: { {"A", "B"}, {"C", "A"}, {"F", "D"} }
		String[][] result = new String[numEdges][2];
		int edgeCount = 0;
		
		for (int i = 0; i < numVertices; i++) {
			for (int j = i + 1; j < numVertices; j++) {
				if (edgeMatrix[i][j]) {
					result[edgeCount][0] = labels[i];
					result[edgeCount][1] = labels[j];
					edgeCount++;
				}
			}
		}
		return result;
	}

	public String getGraphString() {
		// Return a string showing the vertices and edges of this graph. The vertices are in sorted order. The two vertices of each edge are in sorted order and the list of all edges are shown in sorted order.
		String[] vertices = this.getVertices();
		Arrays.sort(vertices);

		String[][] edges = this.getEdges();
		for (String[] edge : edges) {
			Arrays.sort(edge);
		}

		// comparator with lambda expression
		java.util.Comparator<String[]> comp = (String[] a, String[] b) -> {
			if (!a[0].equals(b[0])) {
				return a[0].compareTo(b[0]);
			} else {
				return a[1].compareTo(b[1]);
			}
		};

		Arrays.sort(edges, comp);

		String s = "Vertices: " + Arrays.toString(vertices);
		s += "\nEdges:";
		for (String[] edge : edges) {
			s += "\n" + Arrays.toString(edge);
		}

		return s;
	}

	public String getMatrixString() {
		// Returns a string containing the adjacency matrix for this graph. The entire adjacency matrix is not necessarily included. Only rows and columns corresponding to vertices are provided. True values are shown as "T" and false values are shown as "-". The rows and columns are labeled with both the index as well as the vertex label.
		String s = "";
		boolean n;

		// column headings (labels)
		s += "    ";
		for (int i = 0; i < numVertices; i++) {
			s += String.format("$3s", labels[i]);
		}
		s += "\n";

		// column headings (rows)
		s += "    ";
		for (int i = 0; i < numVertices; i++) {
			s += String.format("$3d", i);
		}
		s += "\n\n";

		// individual rows, with row heading before each
		for (int r = 0; r < numVertices; r++) {
			s += String.format("%s", labels[r]);
			s += String.format(" %-2s", r);
			for (int c = 0; c < numVertices; c++) {
				n = edgeMatrix[r][c];
				if (n == false) {
					s = s + String.format("%3s", "-");
				} else {
					s = s + String.format("%3s", "T");
				}
			}
			s += "\n";
		}

		return s;
	}

	public String toString() {
		// Returns a string representation of this Graph.
		return "Graph with " + getVertices() + " vertices and " + getEdges() + " edges\n" +
			getGraphString() + "\n" +
			getMatrixString();
	}
}
