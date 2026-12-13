<%-- Form gửi yêu cầu bảo hành / lắp đặt cho món đã giao (F12 – Nguyễn Ngọc Tường Vy). Form multipart: token CSRF gửi trên URL vì CsrfFilter đọc trước khi servlet nhận multipart. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <link href="${ctx}/assets/css/warranty.css" rel="stylesheet">
    <title><fmt:message key="warranty.form.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <p class="small"><a class="u" href="${ctx}/account/orders/view?id=${item.order.id}">← <fmt:message key="header.myOrders"/></a></p>
            <h1><fmt:message key="warranty.form.heading"/></h1>
            <p><b><c:out value="${item.productName}"/></b><c:if test="${not empty item.variantDesc}"> · <c:out value="${item.variantDesc}"/></c:if></p>
            <p class="grey small"><fmt:message key="warranty.order"/>: <span class="mono"><c:out value="${item.order.code}"/></span></p>
        </div>

        <c:choose>
            <c:when test="${item.warrantyMonths == 0}"><div class="wc-until paid"><fmt:message key="warranty.form.none"/></div></c:when>
            <c:when test="${item.underWarranty}"><div class="wc-until ok"><fmt:message key="warranty.form.until"><fmt:param value="${item.warrantyUntilText}"/></fmt:message></div></c:when>
            <c:otherwise><div class="wc-until paid"><fmt:message key="warranty.form.paid"><fmt:param value="${item.warrantyUntilText}"/></fmt:message></div></c:otherwise>
        </c:choose>

        <c:if test="${not empty error and empty errors}"><div class="alert alert-danger" role="alert"><span><c:out value="${error}"/></span></div></c:if>

        <form class="rv-form" method="post" enctype="multipart/form-data"
              action="${ctx}/account/warranty/new?_csrf=${sessionScope.csrfToken}">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="item" value="${item.id}">

            <fieldset class="rv-field">
                <legend><fmt:message key="warranty.type"/></legend>
                <div class="wc-types">
                    <c:forEach var="t" items="${['REPAIR','MAINTENANCE','ASSEMBLY']}">
                        <label><input type="radio" name="type" value="${t}" required ${form.type == t ? 'checked' : ''}><b><fmt:message key="warranty.type.${t}"/></b><small><fmt:message key="warranty.typeHint.${t}"/></small></label>
                    </c:forEach>
                </div>
                <c:if test="${not empty errors.type}"><p class="sum-err small"><c:out value="${errors.type}"/></p></c:if>
            </fieldset>

            <div class="rv-field">
                <label for="wcDesc"><fmt:message key="warranty.description"/></label>
                <textarea id="wcDesc" name="description" rows="5" maxlength="2000" required class="input ta"><c:out value="${form.description}"/></textarea>
                <c:if test="${not empty errors.description}"><p class="sum-err small"><c:out value="${errors.description}"/></p></c:if>
            </div>

            <div class="rv-field">
                <label for="wcAddr"><fmt:message key="warranty.address"/></label>
                <c:choose>
                    <c:when test="${empty addresses}">
                        <p class="sum-err small"><fmt:message key="warranty.form.noAddress"/> <a class="u" href="${ctx}/account/addresses/new"><fmt:message key="header.addressBook"/></a></p>
                    </c:when>
                    <c:otherwise>
                        <select id="wcAddr" name="addressId" class="input" required>
                            <c:forEach var="a" items="${addresses}">
                                <option value="${a.id}" ${(not empty form.addressId ? form.addressId == a.id : a.defaultAddress) ? 'selected' : ''}><c:out value="${a.receiver}"/> · <c:out value="${a.fullText}"/></option>
                            </c:forEach>
                        </select>
                    </c:otherwise>
                </c:choose>
                <c:if test="${not empty errors.addressId}"><p class="sum-err small"><c:out value="${errors.addressId}"/></p></c:if>
            </div>

            <div class="rv-field">
                <label for="wcDate"><fmt:message key="warranty.preferredDate"/></label>
                <input type="date" id="wcDate" name="preferredDate" class="input" min="${minDateIso}" max="${maxDateIso}" value="<c:out value='${form.preferredDate}'/>">
                <p class="small grey"><fmt:message key="warranty.form.preferredHint"/></p>
                <c:if test="${not empty errors.preferredDate}"><p class="sum-err small"><c:out value="${errors.preferredDate}"/></p></c:if>
            </div>

            <div class="rv-field">
                <label for="wcImages"><fmt:message key="warranty.images"/></label>
                <input type="file" id="wcImages" name="images" accept="image/*" multiple>
                <p class="small grey"><fmt:message key="warranty.form.imagesHint"><fmt:param value="${maxImages}"/></fmt:message></p>
                <c:if test="${not empty errors.images}"><p class="sum-err small"><c:out value="${errors.images}"/></p></c:if>
            </div>

            <div class="rv-actions">
                <button type="submit" class="btn btn-ink" ${empty addresses ? 'disabled' : ''}><fmt:message key="warranty.form.submit"/></button>
                <a class="btn btn-line" href="${ctx}/account/orders/view?id=${item.order.id}"><fmt:message key="common.cancel"/></a>
            </div>
        </form>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
