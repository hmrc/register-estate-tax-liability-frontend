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

package controllers

import base.SpecBase
import config.annotations.TaxLiability
import forms.YesNoFormProviderWithArguments
import models.{CYMinus4TaxYear, NormalMode, TaxYearRange}
import navigation.Navigator
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.mockito.Mockito
import pages.CYMinusFourYesNoPage
import play.api.data.Form
import play.api.inject.bind
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import repositories.SessionRepository
import uk.gov.hmrc.play.language.LanguageUtils
import views.html.CYMinusFourYesNoView

import scala.concurrent.Future

class CYMinusFourLiabilityControllerSpec extends SpecBase {

  override def onwardRoute = Call("GET", "/foo")

  val formProvider = new YesNoFormProviderWithArguments()

  def form(arguments: Seq[Any]): Form[Boolean] = formProvider.withPrefix("cyMinusFourYesNo.liability", arguments)

  val languageUtils: LanguageUtils = injector.instanceOf[LanguageUtils]
  val taxYearStart: String         = new TaxYearRange(languageUtils).startYear(CYMinus4TaxYear)
  val taxYearEnd: String           = new TaxYearRange(languageUtils).endYear(CYMinus4TaxYear)

  val taxYear: String = s"$taxYearStart to $taxYearEnd"

  lazy val cyMinusFourLiabilityControllerRoute: String =
    routes.CYMinusFourLiabilityController.onPageLoad(NormalMode).url

  "CYMinusFourLiability Controller" must {

    "return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers)).build()

      val formWithArgs = form(Seq(taxYearStart, taxYearEnd))

      val request = FakeRequest(GET, cyMinusFourLiabilityControllerRoute)

      val result = route(application, request).value

      val view = application.injector.instanceOf[CYMinusFourYesNoView]

      status(result) mustEqual OK

      contentAsString(result) mustEqual
        view(formWithArgs, taxYear, NormalMode)(using request, messages).toString

      application.stop()
    }

    "populate the view correctly on a GET when the question has previously been answered" in {

      val userAnswers = emptyUserAnswers.set(CYMinusFourYesNoPage, true).success.value

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      val formWithArgs = form(Seq(taxYearStart, taxYearEnd))

      val request = FakeRequest(GET, cyMinusFourLiabilityControllerRoute)

      val view = application.injector.instanceOf[CYMinusFourYesNoView]

      val result = route(application, request).value

      status(result) mustEqual OK

      contentAsString(result) mustEqual
        view(formWithArgs.fill(true), taxYear, NormalMode)(using request, messages).toString

      application.stop()
    }

    "redirect to the next page when valid data is submitted" in {

      val mockPlaybackRepository = Mockito.mock(classOf[SessionRepository])

      when(mockPlaybackRepository.set(any())).thenReturn(Future.successful(true))

      val application =
        applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(bind[Navigator].qualifiedWith(classOf[TaxLiability]).toInstance(fakeNavigator))
          .build()

      val request =
        FakeRequest(POST, cyMinusFourLiabilityControllerRoute)
          .withFormUrlEncodedBody(("value", "true"))

      val result = route(application, request).value

      status(result) mustEqual SEE_OTHER

      redirectLocation(result).value mustEqual onwardRoute.url

      application.stop()
    }

    "return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers)).build()

      val formWithArgs = form(Seq(taxYearStart, taxYearEnd))

      val request =
        FakeRequest(POST, cyMinusFourLiabilityControllerRoute)
          .withFormUrlEncodedBody(("value", ""))

      val boundForm = formWithArgs.bind(Map("value" -> ""))

      val view = application.injector.instanceOf[CYMinusFourYesNoView]

      val result = route(application, request).value

      status(result) mustEqual BAD_REQUEST

      contentAsString(result) mustEqual
        view(boundForm, taxYear, NormalMode)(using request, messages).toString

      application.stop()
    }

    "redirect to Session Expired for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      val request = FakeRequest(GET, cyMinusFourLiabilityControllerRoute)

      val result = route(application, request).value

      status(result) mustEqual SEE_OTHER

      redirectLocation(result).value mustEqual controllers.routes.SessionExpiredController.onPageLoad.url

      application.stop()
    }

    "redirect to Session Expired for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      val request =
        FakeRequest(POST, cyMinusFourLiabilityControllerRoute)
          .withFormUrlEncodedBody(("value", "true"))

      val result = route(application, request).value

      status(result) mustEqual SEE_OTHER

      redirectLocation(result).value mustEqual controllers.routes.SessionExpiredController.onPageLoad.url

      application.stop()
    }
  }

}
