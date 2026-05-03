/*
 * CSCI 310 - Data Structures
 * HW 03 - Graph Class, Part 1
 * Alexander Brown
*/

// Single exception used for the entire String Graph project.
public class GraphException extends RuntimeException {
	public GraphException() {
		// Default constructor
		super();
	}

	public GraphException(String s) {
		// Constructs a graphException with the specified detail message.
		super(s);
	}
}
