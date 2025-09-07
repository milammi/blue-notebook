trait Searchable

class Piece(val name: String) extends Searchable:
  override def toString: String = name

class Person(val name: String) extends Searchable:
  override def toString: String = name