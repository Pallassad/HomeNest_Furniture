<%-- Danh sách showroom đang hoạt động (F11). Không cần đăng nhập.
     Mỗi thẻ có nút Đặt lịch -> /appointments/new?showroomId=..
     Showroom chưa có ảnh thì dùng khối màu (màu xoay vòng theo thứ tự). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="showroom.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap sr-page">
    <div class="acc-head acc-head-row">
        <div>
            <h1><fmt:message key="showroom.heading"/></h1>
            <p class="grey"><fmt:message key="showroom.lead"/></p>
        </div>
        <a href="${ctx}/appointments/new?type=HOME_VISIT" class="btn btn-line"><fmt:message key="showroom.homeVisitCta"/></a>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <c:choose>
        <c:when test="${empty showrooms}">
            <div class="acc-empty">
                <b><fmt:message key="showroom.empty"/></b>
                <p class="grey"><fmt:message key="showroom.emptyHint"/></p>
                <a href="${ctx}/appointments/new?type=HOME_VISIT" class="btn btn-ink"><fmt:message key="showroom.homeVisitCta"/></a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="sr-grid">
                <c:forEach var="s" items="${showrooms}" varStatus="st">
                    <article class="sr-card">
                        <div class="sr-art sr-c${st.index % 4}">
                            <c:if test="${not empty s.imageUrl}">
                                <img src="${fn:startsWith(s.imageUrl, '/') ? ctx : ''}<c:out value='${s.imageUrl}'/>" alt="<c:out value='${s.name}'/>" loading="lazy">
                            </c:if>
                            <span class="sr-prov"><c:out value="${s.province}"/></span>
                        </div>
                        <div class="sr-body">
                            <h2><c:out value="${s.name}"/></h2>
                            <dl class="sr-facts">
                                <div><dt><fmt:message key="showroom.address"/></dt><dd><c:out value="${s.address}"/></dd></div>
                                <div><dt><fmt:message key="showroom.hours"/></dt><dd><fmt:message key="showroom.hoursDaily"><fmt:param value="${s.hoursText}"/></fmt:message></dd></div>
                                <div><dt><fmt:message key="showroom.phone"/></dt><dd><a class="u" href="tel:${s.phone}"><c:out value="${s.phone}"/></a></dd></div>
                            </dl>
                            <div class="sr-actions">
                                <a href="${ctx}/appointments/new?showroomId=${s.id}" class="btn btn-ink"><fmt:message key="showroom.book"/></a>
                                <c:choose>
                                    <c:when test="${not empty s.mapUrl}">
                                        <a href="<c:out value='${s.mapUrl}'/>" class="u" target="_blank" rel="noopener noreferrer"><fmt:message key="showroom.openMap"/></a>
                                    </c:when>
                                    <c:otherwise>
                                        <c:url var="gmaps" value="https://www.google.com/maps/search/"><c:param name="api" value="1"/><c:param name="query" value="${s.address}, ${s.province}"/></c:url>
                                        <a href="${gmaps}" class="u" target="_blank" rel="noopener noreferrer"><fmt:message key="showroom.openMap"/></a>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <section class="sr-visit">
        <div>
            <h2><fmt:message key="showroom.visitTitle"/></h2>
            <p><fmt:message key="showroom.visitText"/></p>
        </div>
        <a href="${ctx}/appointments/new?type=HOME_VISIT" class="btn btn-ink"><fmt:message key="showroom.homeVisitCta"/></a>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
