/*
 * Copyright 2009-2011 WorldWide Conferencing, LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.liftweb
package mapper

import org.specs2.mutable.Specification

/**
 * Field discovery must only pick up fields the entity actually owns. An accessor
 * that hands back another entity's field instance is not a column of this table:
 * MetaMapper renames whatever it discovers via setName_!, so adopting a foreign
 * field renames a live column on the other entity and binds this entity's SQL
 * through a field whose owner is a different instance.
 */
class FieldOwnershipSpecs extends Specification {
  "Field ownership Specification".title
  sequential

  "Field discovery" should {
    "not adopt an object field belonging to another entity" in {
      Borrower.mappedFields.map(_.name).toList.sorted must_== List("id", "own")
    }

    "not adopt a field of an entity whose name starts with this entity's name" in {
      Lend.mappedFields.map(_.name).toList.sorted must_== List("id", "own")
    }

    "not adopt a val that holds a field of an entity with a longer name" in {
      Len.mappedFields.map(_.name).toList.sorted must_== List("id", "own")
    }

    "not adopt another entity's object field held in a val with a different name" in {
      Keeper.mappedFields.map(_.name).toList.sorted must_== List("id", "own")
    }

    "find a field whose class is declared next to the entity and starts with its name" in {
      Parcel.mappedFields.map(_.name).toList.sorted must_== List("id", "label")
    }

    "leave the lending entity's field name intact" in {
      Borrower.mappedFields.map(_.name) // force discovery on both entities
      Lender.mappedFields.map(_.name).toList.sorted must_== List("id", "lent")
    }

    "mark a string field as changed when its first value is the default value" in {
      val lender = new Lender
      lender.lent.dirty_? must beFalse
      lender.lent("")
      lender.lent.dirty_? must beTrue
    }

    "still discover fields the entity does own" in {
      Lender.mappedFields.map(_.name).toList must contain("lent")
    }

    // Pins the shapes field discovery has to handle, so the three per-version
    // FieldFinder implementations cannot drift apart silently. User declares its
    // fields in a trait as vals (Scala 3 backs those with `name$lzy<n>` erased to
    // Object); the others use the `object` form.
    "register a bridged field once, not twice" in {
      // Without the bridge filter the synthetic `MappedString thing()` is accepted
      // alongside the real accessor and the column is registered twice.
      Bridged.mappedFields.map(_.name).toList.sorted must_== List("id", "thing")
    }

    "find the same fields on every Scala version" in {
      Dog.mappedFields.map(_.name).toList.sorted must_==
        List("id", "name", "owner", "price", "weight")

      User.mappedFields.map(_.name).toList.sorted must_==
        List("email", "firstName", "id", "lastName", "locale",
             "password", "superUser", "timezone", "uniqueId", "validated")

      SampleModel.mappedFields.map(_.name).toList.sorted must_==
        List("firstName", "id", "moose", "notNull", "status")
    }
  }
}

class Lender extends LongKeyedMapper[Lender] with IdPK {
  def getSingleton = Lender
  object lent extends MappedString(this, 32)
}
object Lender extends Lender with LongKeyedMetaMapper[Lender]

class Borrower extends LongKeyedMapper[Borrower] with IdPK {
  def getSingleton = Borrower
  object own extends MappedString(this, 32)

  // Same accessor name as Lender's field, returning Lender's instance. The
  // return type is Lender$lent$, so a check that only asks "does the return type
  // look like an object field called `lent`" accepts it.
  def lent: Lender.lent.type = Lender.lent
}
object Borrower extends Borrower with LongKeyedMetaMapper[Borrower]

// "Lend" is the start of "Lender", so a check that only compares the start of the
// class name takes Lender$lent$ for a field of Lend.
class Lend extends LongKeyedMapper[Lend] with IdPK {
  def getSingleton = Lend
  object own extends MappedString(this, 32)
  def lent: Lender.lent.type = Lender.lent
}
object Lend extends Lend with LongKeyedMetaMapper[Lend]

// The same, with a val in place of a def. The val has a backing field, which is the
// shape the Scala 2 field finder accepts before it checks the owner.
class Len extends LongKeyedMapper[Len] with IdPK {
  def getSingleton = Len
  object own extends MappedString(this, 32)
  val lent = Lender.lent
}
object Len extends Len with LongKeyedMetaMapper[Len]

class Keeper extends LongKeyedMapper[Keeper] with IdPK {
  def getSingleton = Keeper
  object own extends MappedString(this, 32)
  val kept = Lender.lent
}
object Keeper extends Keeper with LongKeyedMetaMapper[Keeper]

// The field's class is not an inner class of the entity, so its name is
// ParcelLabel and not Parcel$...
class ParcelLabel[T <: Mapper[T]](owner: T) extends MappedString[T](owner, 32)
class Parcel extends LongKeyedMapper[Parcel] with IdPK {
  def getSingleton = Parcel
  val label = new ParcelLabel[Parcel](this)
}
object Parcel extends Parcel with LongKeyedMetaMapper[Parcel]

// A trait declaring the field with its general type, implemented by an `object`
// whose accessor returns the narrower synthetic class. Scala 3 emits a bridge
// `MappedString thing()` next to the real `Bridged$thing$ thing()` so the trait's
// signature is satisfied. Both are public and zero-arg, and Method.equals compares
// return types, so .distinct keeps both unless bridges are filtered out.
trait DeclaresThing[T <: Mapper[T]] { self: T =>
  def thing: MappedString[T]
}

class Bridged extends LongKeyedMapper[Bridged] with IdPK with DeclaresThing[Bridged] {
  def getSingleton = Bridged
  object thing extends MappedString(this, 32)
}
object Bridged extends Bridged with LongKeyedMetaMapper[Bridged]
