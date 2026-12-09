/** A rectangle with a width and a height that can be scaled and compared by area. */
public class Rectangle {
  private double width;
  private double height;

  /**
   * Creates a rectangle with the given dimensions.
   *
   * @param w the width of the rectangle
   * @param h the height of the rectangle
   */
  public Rectangle(double w, double h) {
    this.width = w;
    this.height = h;
  }

  /**
   * Returns the area of this rectangle.
   *
   * @return the width multiplied by the height
   */
  public double area() {
    return width * height;
  }

  /**
   * Scales both dimensions of this rectangle.
   *
   * @param factor the number to multiply the width and the height by
   */
  public void scale(double factor) {
    width = width * factor;
    height = height * factor;
  }

  /**
   * Reports whether this rectangle has a strictly larger area than another.
   *
   * @param other the rectangle to compare with
   * @return true iff the area of this rectangle exceeds the area of {@code other}
   */
  public boolean isLargerThan(Rectangle other) {
    return area() > other.area();
  }
}
