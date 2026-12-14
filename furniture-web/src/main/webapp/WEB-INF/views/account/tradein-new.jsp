<%-- Form gửi yêu cầu thu cũ (F13 – Phạm Nhựt Gia Huy). Multipart: token CSRF gửi trên URL vì CsrfFilter đọc trước khi servlet nhận multipart.
     manual = form có 2 ô chọn loại / tình trạng (AI không sẵn sàng hoặc lần gửi trước đã có 2 ô). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <link href="${ctx}/assets/css/warranty.css" rel="stylesheet">
    <link href="${ctx}/assets/css/tradein.css?v=1" rel="stylesheet">
    <title><fmt:message key="tradein.new.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <p class="small"><a class="u" href="${ctx}/account/trade-ins">← <fmt:message key="tradein.mine.title"/></a></p>
            <h1><fmt:message key="tradein.new.title"/></h1>
        </div>

        <c:if test="${mock}"><div class="wc-until paid" role="status"><fmt:message key="tradein.mockBanner"/></div></c:if>
        <c:if test="${not empty error and empty errors}"><div class="alert alert-danger" role="alert"><span><c:out value="${error}"/></span></div></c:if>

        <form class="rv-form ti-form" method="post" enctype="multipart/form-data" data-ti-form
              data-sending="<fmt:message key='tradein.form.sending'/>" data-max="${maxImages}"
              data-too-many="<fmt:message key='error.tradein.tooManyImages'/>"
              action="${ctx}/account/trade-ins/new?_csrf=${sessionScope.csrfToken}">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${manual}"><input type="hidden" name="manual" value="1"></c:if>

            <div class="rv-field">
                <label for="tiImages"><fmt:message key="tradein.field.images"/></label>
                <input type="file" id="tiImages" name="images" accept="image/jpeg,image/png,image/webp" multiple data-ti-files>
                <p class="small grey" data-ti-names></p>
                <c:if test="${not empty errors}"><p class="small grey"><fmt:message key="tradein.form.reselect"/></p></c:if>
                <c:if test="${not empty errors.images}"><p class="sum-err small"><c:out value="${errors.images}"/></p></c:if>
            </div>

            <div class="rv-field">
                <label for="tiDesc"><fmt:message key="tradein.field.description"/></label>
                <textarea id="tiDesc" name="description" rows="4" maxlength="1000" required class="input ta"><c:out value="${form.description}"/></textarea>
                <c:if test="${not empty errors.description}"><p class="sum-err small"><c:out value="${errors.description}"/></p></c:if>
            </div>

            <div class="rv-field">
                <label for="tiPhone"><fmt:message key="tradein.field.phone"/></label>
                <input type="tel" id="tiPhone" name="phone" maxlength="15" required class="input" value="<c:out value='${form.phone}'/>">
                <c:if test="${not empty errors.phone}"><p class="sum-err small"><c:out value="${errors.phone}"/></p></c:if>
            </div>

            <fieldset class="rv-field">
                <legend><fmt:message key="tradein.field.method"/></legend>
                <div class="wc-types">
                    <c:forEach var="m" items="${['SHOWROOM','PICKUP']}">
                        <label><input type="radio" name="method" value="${m}" data-ti-method ${(empty form.method ? 'SHOWROOM' : form.method) == m ? 'checked' : ''}><b><fmt:message key="tradein.method.${m}"/></b></label>
                    </c:forEach>
                </div>
                <c:if test="${not empty errors.method}"><p class="sum-err small"><c:out value="${errors.method}"/></p></c:if>
            </fieldset>

            <div class="rv-field" data-ti-place="SHOWROOM">
                <label for="tiShowroom"><fmt:message key="tradein.field.showroom"/></label>
                <select id="tiShowroom" name="showroomId" class="input">
                    <c:forEach var="s" items="${showrooms}"><option value="${s.id}" ${form.showroomId == s.id ? 'selected' : ''}><c:out value="${s.name}"/> · <c:out value="${s.address}"/></option></c:forEach>
                </select>
                <c:if test="${not empty errors.showroomId}"><p class="sum-err small"><c:out value="${errors.showroomId}"/></p></c:if>
            </div>

            <div class="rv-field" data-ti-place="PICKUP" hidden>
                <label for="tiAddr"><fmt:message key="tradein.field.address"/></label>
                <c:choose>
                    <c:when test="${empty addresses}">
                        <p class="small"><fmt:message key="tradein.form.noAddress"/> <a class="u" href="${ctx}/account/addresses/new"><fmt:message key="header.addressBook"/></a></p>
                    </c:when>
                    <c:otherwise>
                        <select id="tiAddr" name="addressId" class="input">
                            <c:forEach var="a" items="${addresses}"><option value="${a.id}" ${(not empty form.addressId ? form.addressId == a.id : a.defaultAddress) ? 'selected' : ''}><c:out value="${a.receiver}"/> · <c:out value="${a.fullText}"/></option></c:forEach>
                        </select>
                    </c:otherwise>
                </c:choose>
                <c:if test="${not empty errors.addressId}"><p class="sum-err small"><c:out value="${errors.addressId}"/></p></c:if>
            </div>

            <c:choose>
                <c:when test="${manual}">
                    <p class="small grey"><fmt:message key="tradein.form.manualHint"/></p>
                    <div class="rv-field">
                        <label for="tiType"><fmt:message key="tradein.field.type"/></label>
                        <select id="tiType" name="typeId" class="input" required>
                            <option value=""></option>
                            <c:forEach var="t" items="${types}"><option value="${t.id}" ${form.typeId == t.id ? 'selected' : ''}><c:out value="${t.name}"/> — A <fmt:formatNumber value="${t.priceA}" maxFractionDigits="0"/> · B <fmt:formatNumber value="${t.priceB}" maxFractionDigits="0"/> · C <fmt:formatNumber value="${t.priceC}" maxFractionDigits="0"/> · D <fmt:formatNumber value="${t.priceD}" maxFractionDigits="0"/></option></c:forEach>
                        </select>
                        <c:if test="${not empty errors.typeId}"><p class="sum-err small"><c:out value="${errors.typeId}"/></p></c:if>
                    </div>
                    <div class="rv-field">
                        <label for="tiGrade"><fmt:message key="tradein.field.grade"/></label>
                        <select id="tiGrade" name="grade" class="input" required>
                            <option value=""></option>
                            <c:forEach var="g" items="${['A','B','C','D']}"><option value="${g}" ${form.grade == g ? 'selected' : ''}><fmt:message key="tradein.grade.${g}"/></option></c:forEach>
                        </select>
                        <c:if test="${not empty errors.grade}"><p class="sum-err small"><c:out value="${errors.grade}"/></p></c:if>
                        <%@ include file="/WEB-INF/views/tradein/_grades.jspf" %>
                    </div>
                </c:when>
                <c:otherwise>
                    <p class="small grey"><fmt:message key="tradein.form.aiHint"/></p>
                    <p class="small grey"><fmt:message key="tradein.form.privacy"/></p>
                </c:otherwise>
            </c:choose>

            <div class="rv-actions">
                <button type="submit" class="btn btn-ink" data-ti-submit><fmt:message key="tradein.form.submit"/></button>
                <a class="btn btn-line" href="${ctx}/account/trade-ins"><fmt:message key="common.cancel"/></a>
            </div>
        </form>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/tradein.js?v=1"></script>
</body>
</html>
