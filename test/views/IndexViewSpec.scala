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

package views

import views.behaviours.ViewBehaviours
import views.html.IndexView

class IndexViewSpec extends ViewBehaviours {

  private val messageKeyPrefix = "index"

  "Index view" must {

    val application = applicationBuilder().build()

    val view = application.injector.instanceOf[IndexView]

    val applyView = view.apply()(using fakeRequest, messages)

    behave like normalPage(applyView, "index", "guidance")

    "display the expected page content" in {

      val doc = asDocument(applyView)

      assertPageTitleEqualsMessage(doc, s"$messageKeyPrefix.heading")

      assertContainsMessages(doc, s"$messageKeyPrefix.heading")
    }

    "render the same content via render, f, and ref methods for test coverage" in {
      view.render(fakeRequest, messages) mustBe applyView
      view.f()(fakeRequest, messages)    mustBe applyView
      view.ref                           mustBe view
    }

  }

}
