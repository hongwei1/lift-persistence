package net.liftweb.util

import scala.reflect.ClassTag

/**
 * Scala 3 has no runtime TypeTag, so a ClassTag stands in for it. A ClassTag holds
 * only the class and not its type arguments: the tags of `Box[Long]` and
 * `Box[String]` are equal here, while on Scala 2 they differ.
 */
object ReflectionCompat {
  type TypeTag[A] = ClassTag[A]

  inline def typeTag[A](using tag: ClassTag[A]): ClassTag[A] = tag
}
