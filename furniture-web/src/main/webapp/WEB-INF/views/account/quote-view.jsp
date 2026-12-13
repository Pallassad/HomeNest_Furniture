<%-- Chi tiết báo giá của tôi (F9 – Nguyễn Ngọc Tường Vy). Đồng ý / từ chối chỉ hiện khi báo giá còn hạn. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/quote.css" rel="stylesheet">
    <title><c:out value="${q.code}"/> · <fmt:message key="quotes.mine.nav"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <p class="small"><a class="u" href="${ctx}/account/quotes">← <fmt:message key="quotes.mine.nav"/></a></p>
            <h1 class="mono"><c:out value="${q.code}"/></h1>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>
        <%@ include file="/WEB-INF/views/quote/_detail.jspf" %>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
