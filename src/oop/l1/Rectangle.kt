package oop.l1

class Rectangle (
    val width : Double,
    val height : Double
){
    fun getArea() : Double{
        return width * height
    }
    fun getPerimeter(): Double{
        return 2 * (width + height)
    }
}
fun main(){
    val rectangle = Rectangle(8.9, 6.5)
    println("Ширина: ${rectangle.width}, Высота: ${rectangle.height}")
    println("Площадь: ${rectangle.getArea()}")
    println("Периметр: ${rectangle.getPerimeter()}")
}