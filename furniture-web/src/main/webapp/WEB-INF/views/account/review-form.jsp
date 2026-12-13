<%-- Form viết đánh giá cho món đã giao (F10 – Nguyễn Ngọc Tường Vy). Form multipart: token CSRF gửi trên URL vì CsrfFilter đọc trước khi servlet nhận multipart. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <title><fmt:message key="reviews.form.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <p class="small"><a class="u" href="${ctx}/account/orders/view?id=${item.orderId}">← <fmt:message key="header.myOrders"/></a></p>
            <h1><fmt:message key="reviews.form.heading"/></h1>
            <p><b><c:out value="${item.productName}"/></b></p>
            <p class="grey small"><fmt:message key="reviews.form.deliveredAt"><fmt:param value="${deliveredText}"/></fmt:message></p>
        </div>

        <c:if test="${not empty error and empty errors}"><div class="alert alert-danger" role="alert"><span><c:out value="${error}"/></span></div></c:if>

        <form class="rv-form" method="post" enctype="multipart/form-data"
              action="${ctx}/account/reviews/new?_csrf=${sessionScope.csrfToken}">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="item" value="${item.orderItemId}">

            <fieldset class="rv-field">
                <legend><fmt:message key="reviews.form.rating"/></legend>
                <div class="rv-pick">
                    <c:forEach var="n" begin="1" end="5">
                        <c:set var="star" value="${6 - n}"/>
                        <input type="radio" name="rating" id="rate${star}" value="${star}" required ${rating == star ? 'checked' : ''}>
                        <label for="rate${star}" title="<fmt:message key='reviews.filterStars'><fmt:param value='${star}'/></fmt:message>"><span class="sr-only"><fmt:message key="reviews.filterStars"><fmt:param value="${star}"/></fmt:message></span>★</label>
                    </c:forEach>
                </div>
                <c:if test="${not empty errors.rating}"><p class="sum-err small"><c:out value="${errors.rating}"/></p></c:if>
            </fieldset>

            <div class="rv-field">
                <label for="rvContent"><fmt:message key="reviews.form.content"/></label>
                <textarea id="rvContent" name="content" rows="5" maxlength="2000" class="input ta"><c:out value="${content}"/></textarea>
                <c:if test="${not empty errors.content}"><p class="sum-err small"><c:out value="${errors.content}"/></p></c:if>
            </div>

            <div class="rv-field">
                <label for="rvImages"><fmt:message key="reviews.form.images"/></label>
                <input type="file" id="rvImages" name="images" accept="image/*" multiple>
                <p class="small grey"><fmt:message key="reviews.form.imagesHint"><fmt:param value="${maxImages}"/></fmt:message></p>
                <c:if test="${not empty errors.images}"><p class="sum-err small"><c:out value="${errors.images}"/></p></c:if>
            </div>

            <div class="rv-actions">
                <button type="submit" class="btn btn-ink"><fmt:message key="reviews.form.submit"/></button>
                <a class="btn btn-line" href="${ctx}/account/orders/view?id=${item.orderId}"><fmt:message key="common.cancel"/></a>
            </div>
        </form>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
