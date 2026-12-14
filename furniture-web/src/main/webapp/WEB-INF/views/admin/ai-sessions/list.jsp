<%-- Danh sách phiên tư vấn AI (F8 – Phạm Nhựt Gia Huy). STAFF và ADMIN chỉ xem. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/advisor.css?v=1" rel="stylesheet">
    <title><fmt:message key="ai.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="ai.admin.title" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <c:if test="${mock}"><div class="alert alert-info" role="status"><span><fmt:message key="ai.mockBanner"/></span></div></c:if>
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="ai.admin.title"/></h1><p><fmt:message key="ai.admin.readOnly"/></p></div>
            </div>

            <div class="card">
                <form class="toolbar" method="get" action="${ctx}/admin/ai-sessions" role="search">
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="ai.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='ai.admin.search'/>" value="<c:out value='${q}'/>">
                    </label>
                    <select name="group" aria-label="<fmt:message key='ai.col.group'/>">
                        <option value=""><fmt:message key="ai.admin.allGroups"/></option>
                        <c:forEach var="g" items="${['HOME','OFFICE','RESTAURANT']}"><option value="${g}" ${group == g ? 'selected' : ''}><fmt:message key="catalog.group.${g}"/></option></c:forEach>
                    </select>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q or not empty group}"><a class="btn ghost" href="${ctx}/admin/ai-sessions"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="ai.col.title"/></th>
                            <th><fmt:message key="ai.col.customer"/></th>
                            <th><fmt:message key="ai.col.group"/></th>
                            <th class="right"><fmt:message key="ai.col.budget"/></th>
                            <th class="right"><fmt:message key="ai.col.messages"/></th>
                            <th><fmt:message key="ai.col.updated"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="x" items="${result.items}">
                            <tr>
                                <td><a href="${ctx}/admin/ai-sessions/view?id=${x.id}"><b><c:out value="${x.title}"/></b></a></td>
                                <td><c:out value="${x.user.fullName}"/><span class="inv-sub">@<c:out value="${x.user.username}"/></span></td>
                                <td><fmt:message key="catalog.group.${x.spaceGroup}"/></td>
                                <td class="right num"><c:if test="${not empty x.budget}"><fmt:formatNumber value="${x.budget}" maxFractionDigits="0"/> ₫</c:if></td>
                                <td class="right num">${x.messageCount}</td>
                                <td><c:out value="${x.updatedAtText}"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="6"><div class="empty"><b><fmt:message key="ai.admin.empty"/></b></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/ai-sessions">
                    <c:param name="q" value="${q}"/>
                    <c:param name="group" value="${group}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
