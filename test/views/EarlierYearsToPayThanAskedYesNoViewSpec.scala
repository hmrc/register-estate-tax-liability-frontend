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

import models.NormalMode
import play.twirl.api.HtmlFormat
import views.behaviours.ViewBehaviours
import views.html.EarlierYearsToPayThanAskedYesNoView

class EarlierYearsToPayThanAskedYesNoViewSpec extends ViewBehaviours {

  val messageKeyPrefix = "earlierYearsLiabilityYesNo"
  val taxYear          = "2000"

  lazy val submitRoute = controllers.routes.CYMinusThreeEarlierYearsLiabilityController.onSubmit(NormalMode)

  "EarlierYearsToPayThanAskedYesNoView view" must {

    val view = viewFor[EarlierYearsToPayThanAskedYesNoView](Some(emptyUserAnswers))

    def applyView(): HtmlFormat.Appendable =
      view.apply(taxYear, NormalMode, submitRoute)(using fakeRequest, messages)

    behave like dynamicTitlePage(applyView(), messageKeyPrefix, taxYear)

    behave like pageWithBackLink(applyView())

    behave like pageWithASubmitButton(applyView())

    "cover generated Twirl methods (render, f, ref)" in {
      val expectedHtml = applyView()

      view.render(taxYear, NormalMode, submitRoute, fakeRequest, messages) mustBe expectedHtml
      view.f(taxYear, NormalMode, submitRoute)(fakeRequest, messages)      mustBe expectedHtml
      view.ref                                                             mustBe view
    }

  }

}
