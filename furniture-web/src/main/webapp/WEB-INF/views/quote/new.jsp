<%-- Gửi yêu cầu báo giá doanh nghiệp (F9 – Nguyễn Ngọc Tường Vy). Khách vãng lai gửi được; đã đăng nhập thì điền sẵn họ tên, email, SĐT.
     Ô website là bẫy chống spam (ẩn bằng CSS), người thật không nhìn thấy. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/quote.css" rel="stylesheet">
    <title><fmt:message key="quotes.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap sr-page appt-page">
    <div class="acc-head">
        <h1><fmt:message key="quotes.title"/></h1>
        <p class="grey"><fmt:message key="quotes.intro"/></p>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="appt-layout">
        <form class="acc-card" action="${ctx}/quotes/new" method="post" novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <div class="hp" aria-hidden="true"><label>Website<input type="text" name="website" tabindex="-1" autocomplete="off"></label></div>
            <div class="fields">
                <c:set var="fieldCls" value="field"/>
                <c:set var="inpCls" value="input"/>
                <%@ include file="/WEB-INF/views/quote/_fields.jspf" %>
            </div>
            <div class="acc-actions">
                <button type="submit" class="btn btn-ink"><fmt:message key="quotes.submit"/></button>
                <a href="${ctx}/" class="btn btn-line"><fmt:message key="common.cancel"/></a>
            </div>
        </form>

        <aside class="appt-aside">
            <h2><fmt:message key="quotes.aside.title"/></h2>
            <ol>
                <li><fmt:message key="quotes.aside.step1"/></li>
                <li><fmt:message key="quotes.aside.step2"/></li>
                <li><fmt:message key="quotes.aside.step3"/></li>
            </ol>
            <c:if test="${not empty sessionScope.currentUser}">
                <p class="grey small"><a class="u" href="${ctx}/account/quotes"><fmt:message key="quotes.mine.nav"/></a></p>
            </c:if>
        </aside>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
