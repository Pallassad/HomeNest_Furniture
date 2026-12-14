<%-- Xem hội thoại tư vấn AI (F8 – Phạm Nhựt Gia Huy). Chỉ đọc: không có nút giỏ hàng, nhân viên không trả lời thay AI. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/advisor.css?v=1" rel="stylesheet">
    <title><c:out value="${s.title}"/> · <fmt:message key="ai.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="ai.admin.title" var="crumb"/>
<c:set var="crumbHref" value="/admin/ai-sessions"/>
<c:set var="crumbSub" value="${s.title}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1><c:out value="${s.title}"/></h1>
                    <div class="meta">
                        <span><c:out value="${s.user.fullName}"/> (@<c:out value="${s.user.username}"/>)</span>
                        <span><fmt:message key="catalog.group.${s.spaceGroup}"/></span>
                        <c:if test="${not empty s.areaM2}"><span><fmt:formatNumber value="${s.areaM2}" maxFractionDigits="1"/> m²</span></c:if>
                        <c:if test="${not empty s.budget}"><span><fmt:formatNumber value="${s.budget}" maxFractionDigits="0"/> ₫</span></c:if>
                        <c:if test="${not empty s.style}"><span><c:out value="${s.style}"/></span></c:if>
                        <c:if test="${not empty s.peopleCount}"><span>${s.peopleCount}</span></c:if>
                    </div>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/ai-sessions"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>
            <c:if test="${mock}"><div class="alert alert-info" role="status"><span><fmt:message key="ai.mockBanner"/></span></div></c:if>
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>
            <p class="muted"><fmt:message key="ai.admin.readOnly"/></p>

            <div class="card ai-log ai-admin">
                <c:set var="showCart" value="false"/>
                <c:forEach var="m" items="${s.messages}"><%@ include file="/WEB-INF/views/advisor/_message.jspf" %></c:forEach>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
