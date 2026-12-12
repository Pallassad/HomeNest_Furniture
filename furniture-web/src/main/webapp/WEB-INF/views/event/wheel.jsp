<%-- Vòng quay may mắn (07/12). AuthFilter bắt đăng nhập. unlimited = EventServiceLocal.UNLIMITED_SPINS (đang test: quay thoải mái).
     Hiệu ứng (đèn viền, kim nảy, tiếng tách, pháo giấy) nằm trong lucky-wheel.js. Mỗi sự kiện đang chạy là 1 thẻ có vòng quay;
     lucky-wheel.js vẽ vòng quay (SVG) từ danh sách <li> ẩn, gửi POST /events/spin rồi quay tới đúng ô server chọn.
     Chữ cho JS nằm ở data-* của #lw (giá trị không được chứa dấu ").
     10/12 (@huy): tên / mã người dùng nhập trong fmt:param bọc fn:escapeXml (chống XSS). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/event.css?v=3" rel="stylesheet">
    <title><fmt:message key="event.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap lw" id="lw" data-api="${ctx}/events/spin" data-csrf="${sessionScope.csrfToken}"
      data-spinning="<fmt:message key='event.spinning'/>" data-won="<fmt:message key='event.won'/>"
      data-lost="<fmt:message key='event.lost'/>" data-your-code="<fmt:message key='event.yourCode'/>"
      data-copy="<fmt:message key='event.copy'/>" data-copied="<fmt:message key='event.copied'/>"
      data-until="<fmt:message key='event.couponEnd'/>" data-error="<fmt:message key='event.error'/>"
      data-unlimited="${unlimited}" data-again="<fmt:message key='event.again'/>" data-spun="<fmt:message key='event.spun'/>">
    <div class="acc-head">
        <h1><fmt:message key="event.heading"/></h1>
        <p class="grey"><fmt:message key="event.lead"/></p>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <c:if test="${unlimited}"><div class="lw-test"><fmt:message key="event.testMode"/></div></c:if>

    <c:if test="${empty events}">
        <div class="lw-empty"><fmt:message key="event.none"/></div>
    </c:if>

    <c:forEach var="e" items="${events}">
        <c:set var="done" value="${spunByEvent[e.id]}"/>
        <section class="lw-card" data-event="${e.id}" data-title="<c:out value='${e.title}'/>">
            <div class="lw-wheel">
                <span class="lw-pointer" aria-hidden="true"></span>
                <svg class="lw-svg" viewBox="-100 -100 200 200" role="img" aria-label="<c:out value='${e.title}'/>"></svg>
                <ol class="lw-data" hidden>
                    <c:forEach var="p" items="${e.prizes}"><li data-id="${p.id}" data-label="<c:out value='${p.label}'/>"></li></c:forEach>
                </ol>
            </div>
            <div class="lw-info">
                <h2><c:out value="${e.title}"/></h2>
                <c:if test="${not empty e.description}"><p><c:out value="${e.description}"/></p></c:if>
                <p class="grey small"><fmt:message key="event.until"><fmt:param value="${e.endAtText}"/></fmt:message></p>
                <c:choose>
                    <c:when test="${empty done or unlimited}">
                        <button type="button" class="btn btn-ink lw-btn" data-spin><fmt:message key="${empty done ? 'event.spin' : 'event.again'}"/></button>
                        <div class="lw-result" aria-live="polite" hidden></div>
                    </c:when>
                    <c:otherwise>
                        <button type="button" class="btn btn-ink" disabled><fmt:message key="event.spun"/></button>
                        <div class="lw-result">
                            <c:choose>
                                <c:when test="${empty done.coupon}"><b><fmt:message key="event.lost"/></b></c:when>
                                <c:otherwise>
                                    <b><fmt:message key="event.won"><fmt:param value="${fn:escapeXml(done.prizeLabel)}"/></fmt:message></b>
                                    <span class="grey small"><fmt:message key="event.yourCode"/></span>
                                    <span class="lw-code"><c:out value="${done.coupon.code}"/></span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>
    </c:forEach>

    <h2 class="lw-mine-title"><fmt:message key="event.mine"/></h2>
    <div class="lw-table-wrap">
        <table class="lw-table">
            <thead>
            <tr>
                <th><fmt:message key="event.col.event"/></th>
                <th><fmt:message key="event.col.prize"/></th>
                <th><fmt:message key="event.col.code"/></th>
                <th><fmt:message key="event.col.time"/></th>
            </tr>
            </thead>
            <tbody id="lwMine">
            <c:forEach var="s" items="${spins}">
                <tr data-event="${s.event.id}">
                    <td><c:out value="${s.event.title}"/></td>
                    <td><c:out value="${s.prizeLabel}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${empty s.coupon}">—</c:when>
                            <c:otherwise>
                                <span class="lw-code"><c:out value="${s.coupon.code}"/></span>
                                <c:if test="${not empty s.coupon.description}"><br><span class="grey small"><c:out value="${s.coupon.description}"/></span></c:if>
                                <br><span class="grey small"><fmt:message key="event.couponEnd"><fmt:param value="${s.couponEndText}"/></fmt:message></span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td><c:out value="${s.spunAtText}"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty spins}">
                <tr class="lw-none"><td colspan="4" class="grey"><fmt:message key="event.mine.empty"/></td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/lucky-wheel.js?v=3"></script>
</body>
</html>
