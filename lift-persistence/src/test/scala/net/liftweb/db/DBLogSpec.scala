/*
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
package db

import java.sql.DriverManager

import org.specs2.mutable.Specification

class DBLogSpec extends Specification {
  "A logged prepared statement" should {
    "show the value of each parameter" in {
      loggedQuery("SELECT 1 WHERE 5 = ? AND 6 = ?", 5, 6) must_== "SELECT 1 WHERE 5 = 5 AND 6 = 6"
    }

    "leave a question mark inside a string literal as it is" in {
      loggedQuery("SELECT 'why?' WHERE 5 = ?", 5) must_== "SELECT 'why?' WHERE 5 = 5"
    }

    "leave a question mark after an escaped quote as it is" in {
      loggedQuery("SELECT 'it''s?' WHERE 5 = ?", 5) must_== "SELECT 'it''s?' WHERE 5 = 5"
    }

    "leave a question mark inside a block comment as it is" in {
      loggedQuery("SELECT /* why? */ 1 WHERE 5 = ?", 5) must_== "SELECT /* why? */ 1 WHERE 5 = 5"
    }

    "leave a question mark inside a line comment as it is" in {
      loggedQuery("SELECT 1 -- why?\nWHERE 5 = ?", 5) must_== "SELECT 1 -- why?\nWHERE 5 = 5"
    }

    "leave a question mark inside a quoted name as it is" in {
      loggedQuery("SELECT 1 AS \"why?\" WHERE 5 = ?", 5) must_== "SELECT 1 AS \"why?\" WHERE 5 = 5"
    }

    "not take a minus sign or a division for a comment" in {
      loggedQuery("SELECT 4 - 2, 4 / 2 WHERE 5 = ?", 5) must_== "SELECT 4 - 2, 4 / 2 WHERE 5 = 5"
    }

    "not fail on a question mark that is not a parameter" in {
      loggedQuery("SELECT 1 /* why? */ WHERE 5 = 5") must_== "SELECT 1 /* why? */ WHERE 5 = 5"
    }
  }

  /** Runs the query on H2 with the logging proxy and returns the SQL text written to the log. */
  private def loggedQuery(sql: String, params: Int*): String = {
    val connection = DriverManager.getConnection("jdbc:h2:mem:dblog")
    try {
      val statement = DBLog.prepareStatement(connection, sql)
      params.zipWithIndex.foreach { case (value, index) => statement.setInt(index + 1, value) }
      statement.executeQuery()
      val entry = statement.asInstanceOf[DBLog].statementEntries.head.statement
      entry.substring(entry.indexOf('"') + 1, entry.lastIndexOf('"'))
    } finally connection.close()
  }
}
