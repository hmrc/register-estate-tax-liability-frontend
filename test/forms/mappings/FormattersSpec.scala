/*
 * Copyright 2026 HM Revenue & Customs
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

package forms.mappings

import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.data.FormError
import MappingsSpec.*

class FormattersSpec extends AnyWordSpec with Matchers with Formatters {

  private val fieldName = "value"
  private val args      = Seq("2020", "2021")

  "stringFormatterWithArguments" must {

    val formatter = stringFormatterWithArguments("error.required", args)

    "bind a valid string" in {
      formatter.bind(fieldName, Map(fieldName -> "foobar")) mustBe Right("foobar")
    }

    "return the required error with arguments for an empty string" in {
      formatter.bind(fieldName, Map(fieldName -> "")) mustBe Left(Seq(FormError(fieldName, "error.required", args)))
    }

    "return the required error with arguments for an empty map" in {
      formatter.bind(fieldName, Map.empty) mustBe Left(Seq(FormError(fieldName, "error.required", args)))
    }

    "unbind a value" in {
      formatter.unbind(fieldName, "foobar") mustBe Map(fieldName -> "foobar")
    }
  }

  "booleanFormatterWithArguments" must {

    val formatter = booleanFormatterWithArguments("error.required", "error.boolean", args)

    "bind true" in {
      formatter.bind(fieldName, Map(fieldName -> "true")) mustBe Right(true)
    }

    "bind false" in {
      formatter.bind(fieldName, Map(fieldName -> "false")) mustBe Right(false)
    }

    "return the invalid error with arguments for a non-boolean" in {
      formatter.bind(fieldName, Map(fieldName -> "not a boolean")) mustBe Left(
        Seq(FormError(fieldName, "error.boolean", args))
      )
    }

    "return the required error with arguments for an empty value" in {
      formatter.bind(fieldName, Map(fieldName -> "")) mustBe Left(Seq(FormError(fieldName, "error.required", args)))
    }

    "unbind true and false" in {
      formatter.unbind(fieldName, true)  mustBe Map(fieldName -> "true")
      formatter.unbind(fieldName, false) mustBe Map(fieldName -> "false")
    }
  }

  "intFormatter" must {

    val formatter = intFormatter("error.required", "error.wholeNumber", "error.nonNumeric", args)

    "bind a number containing commas" in {
      formatter.bind(fieldName, Map(fieldName -> "1,000")) mustBe Right(1000)
    }

    "return the whole number error for a decimal" in {
      formatter.bind(fieldName, Map(fieldName -> "1.5")) mustBe Left(
        Seq(FormError(fieldName, "error.wholeNumber", args))
      )
    }

    "return the whole number error for a negative decimal" in {
      formatter.bind(fieldName, Map(fieldName -> "-0.5")) mustBe Left(
        Seq(FormError(fieldName, "error.wholeNumber", args))
      )
    }

    "return the non-numeric error for text" in {
      formatter.bind(fieldName, Map(fieldName -> "abc")) mustBe Left(
        Seq(FormError(fieldName, "error.nonNumeric", args))
      )
    }

    "return the non-numeric error for a number too large for an Int" in {
      formatter.bind(fieldName, Map(fieldName -> "9999999999")) mustBe Left(
        Seq(FormError(fieldName, "error.nonNumeric", args))
      )
    }
  }

  "enumerableFormatter" must {

    val formatter = enumerableFormatter[Foo]("error.required", "error.invalid")

    "bind a valid option" in {
      formatter.bind(fieldName, Map(fieldName -> "Baz")) mustBe Right(Baz)
    }

    "return the invalid error for an unknown option" in {
      formatter.bind(fieldName, Map(fieldName -> "Qux")) mustBe Left(Seq(FormError(fieldName, "error.invalid")))
    }

    "unbind a value" in {
      formatter.unbind(fieldName, Bar) mustBe Map(fieldName -> "Bar")
    }
  }

}
