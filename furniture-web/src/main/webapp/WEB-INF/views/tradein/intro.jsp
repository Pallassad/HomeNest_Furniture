<%-- Giới thiệu Thu cũ đổi mới + bảng khung giá (F13 – Phạm Nhựt Gia Huy). Không cần đăng nhập; nút gửi dẫn sang trang cần đăng nhập. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <link href="${ctx}/assets/css/warranty.css" rel="stylesheet">
    <link href="${ctx}/assets/css/tradein.css?v=1" rel="stylesheet">
    <title><fmt:message key="tradein.intro.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap ti-page">
    <div class="acc-head acc-head-row">
        <div>
            <h1><fmt:message key="tradein.intro.title"/></h1>
            <p class="grey"><fmt:message key="tradein.intro.lead"/></p>
        </div>
        <a class="btn btn-ink" href="${ctx}/account/trade-ins/new"><fmt:message key="tradein.cta"/></a>
    </div>

    <ol class="ti-steps">
        <c:forEach var="i" begin="1" end="4"><li><b>${i}</b><span><fmt:message key="tradein.intro.step${i}"/></span></li></c:forEach>
    </ol>

    <h2><fmt:message key="tradein.intro.priceTable"/></h2>
    <div class="ti-table-wrap">
        <table class="ti-table">
            <thead>
            <tr>
                <th><fmt:message key="tradein.col.type"/></th>
                <c:forEach var="g" items="${['A','B','C','D']}"><th class="num"><span class="ti-g ti-g-${g}">${g}</span></th></c:forEach>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="t" items="${types}">
                <tr>
                    <th scope="row"><c:out value="${t.name}"/></th>
                    <c:forEach var="g" items="${['A','B','C','D']}"><td class="num"><fmt:formatNumber value="${t.prices[g]}" maxFractionDigits="0"/></td></c:forEach>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
    <p class="grey small"><fmt:message key="tradein.intro.priceNote"/></p>

    <%@ include file="/WEB-INF/views/tradein/_grades.jspf" %>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/tradein.js?v=1"></script>
</body>
</html>
