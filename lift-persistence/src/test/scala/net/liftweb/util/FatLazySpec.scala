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
package util

import org.specs2.mutable.Specification

class FatLazySpec extends Specification {
  "A FatLazy" should {
    "not be defined before it is read or set" in {
      FatLazy("default").defined_? must beFalse
    }

    "be defined after it is read" in {
      val value = FatLazy("default")
      value.get must_== "default"
      value.defined_? must beTrue
    }

    "be defined after it is set" in {
      val value = FatLazy("default")
      value.set("other")
      value.defined_? must beTrue
    }

    "not be defined after a reset" in {
      val value = FatLazy("default")
      value.set("other")
      value.reset
      value.defined_? must beFalse
    }
  }
}
