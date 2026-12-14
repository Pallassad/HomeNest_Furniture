<%-- Trang chat của 1 phiên tư vấn AI (F8 – Phạm Nhựt Gia Huy). Gửi bằng fetch (advisor.js); tắt JS thì form POST thường. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/advisor.css?v=1" rel="stylesheet">
    <title><c:out value="${s.title}"/> · <fmt:message key="ai.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <p class="small"><a class="u" href="${ctx}/account/advisor">← <fmt:message key="ai.mine.title"/></a></p>
            <h1><c:out value="${s.title}"/></h1>
            <p class="grey small"><fmt:message key="catalog.group.${s.spaceGroup}"/><c:if test="${not empty s.areaM2}"> · <fmt:formatNumber value="${s.areaM2}" maxFractionDigits="1"/> m²</c:if><c:if test="${not empty s.budget}"> · <fmt:formatNumber value="${s.budget}" maxFractionDigits="0"/> ₫</c:if><c:if test="${not empty s.style}"> · <c:out value="${s.style}"/></c:if><c:if test="${not empty s.peopleCount}"> · ${s.peopleCount}</c:if></p>
        </div>
        <c:if test="${mock}"><div class="alert alert-info" role="status"><span><fmt:message key="ai.mockBanner"/></span></div></c:if>
        <%@ include file="/WEB-INF/views/common/flash.jspf" %>
        <p class="small grey"><fmt:message key="ai.privacy"/></p>

        <div id="aiLog" class="ai-log">
            <c:set var="showCart" value="true"/>
            <c:forEach var="m" items="${s.messages}" varStatus="st">
                <c:set var="dangling" value="${s.pending and st.last}"/>
                <%@ include file="/WEB-INF/views/advisor/_message.jspf" %>
            </c:forEach>
        </div>
        <div id="end"></div>

        <c:choose>
            <c:when test="${available and not s.full}">
                <form id="aiAsk" class="ai-ask" method="post" action="${ctx}/account/advisor/send"
                      data-left="${maxQuestions - s.questionCount}" data-tpl="<fmt:message key='ai.left'><fmt:param value='{0}'/></fmt:message>">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="id" value="${s.id}">
                    <label for="aiText" class="sr-only"><fmt:message key="ai.field.question"/></label>
                    <textarea id="aiText" name="text" rows="3" maxlength="${maxInput}" required class="input ta"><c:out value="${aiDraft}"/></textarea>
                    <div class="ai-ask-row">
                        <span id="aiLeft" class="small grey"><fmt:message key="ai.left"><fmt:param value="${maxQuestions - s.questionCount}"/></fmt:message></span>
                        <button type="submit" class="btn btn-ink"><fmt:message key="ai.send"/></button>
                    </div>
                    <p id="aiErr" class="sum-err small" role="alert"></p>
                </form>
            </c:when>
            <c:otherwise>
                <div class="ai-closed">
                    <p><b><c:choose>
                        <c:when test="${s.full}"><fmt:message key="ai.full"><fmt:param value="${maxQuestions}"/></fmt:message></c:when>
                        <c:otherwise><fmt:message key="ai.fallback.notice"/></c:otherwise>
                    </c:choose></b></p>
                    <a class="btn btn-line" href="${ctx}<c:out value='${quickUrl}'/>"><fmt:message key="ai.fallback.open"/></a>
                    <a class="btn btn-ink" href="${ctx}/account/advisor/new"><fmt:message key="ai.newSession"/></a>
                </div>
            </c:otherwise>
        </c:choose>
        <div id="aiI18n" hidden data-thinking="<fmt:message key='ai.thinking'/>" data-error="<fmt:message key='error.ai.failed'/>"></div>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/advisor.js?v=2"></script>
</body>
</html>
