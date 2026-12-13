<%-- Danh sách yêu cầu bảo hành & lắp đặt (F12 – Nguyễn Ngọc Tường Vy, STAFF + ADMIN): tab theo trạng thái, tìm, lọc loại / kỹ thuật viên. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="warranty.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="warranty.admin.crumb" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="nav.warranty"/></h1><p><fmt:message key="warranty.admin.intro"/></p></div>
            </div>

            <div class="card">
                <nav class="tabs">
                    <a class="tab ${empty status ? 'on' : ''}" href="${ctx}/admin/warranty"><fmt:message key="warranty.admin.all"/><span class="c">${empty counts.ALL ? 0 : counts.ALL}</span></a>
                    <c:forEach var="s" items="${statuses}">
                        <a class="tab ${status == s ? 'on' : ''}" href="${ctx}/admin/warranty?status=${s}"><fmt:message key="warranty.status.${s}"/><span class="c">${empty counts[s] ? 0 : counts[s]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/warranty" role="search">
                    <c:if test="${not empty status}"><input type="hidden" name="status" value="<c:out value='${status}'/>"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="warranty.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='warranty.admin.search'/>" value="<c:out value='${q}'/>">
                    </label>
                    <label class="sr-only" for="fType"><fmt:message key="warranty.type"/></label>
                    <select class="inp fsel" id="fType" name="type">
                        <option value=""><fmt:message key="warranty.admin.allTypes"/></option>
                        <c:forEach var="t" items="${['REPAIR','MAINTENANCE','ASSEMBLY']}"><option value="${t}" ${type == t ? 'selected' : ''}><fmt:message key="warranty.type.${t}"/></option></c:forEach>
                    </select>
                    <label class="sr-only" for="fTech"><fmt:message key="warranty.technician"/></label>
                    <select class="inp fsel" id="fTech" name="techId">
                        <option value=""><fmt:message key="warranty.admin.allTechs"/></option>
                        <c:forEach var="u" items="${staffList}"><option value="${u.id}" ${techId == u.id ? 'selected' : ''}><c:out value="${u.fullName}"/></option></c:forEach>
                    </select>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q or not empty status or not empty type or not empty techId}"><a class="btn ghost" href="${ctx}/admin/warranty"><fmt:message key="users.clearFilters"/></a></c:if>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="warranty.code"/></th>
                            <th><fmt:message key="warranty.product"/></th>
                            <th><fmt:message key="warranty.customer"/></th>
                            <th><fmt:message key="warranty.type"/></th>
                            <th><fmt:message key="warranty.scheduledAt"/></th>
                            <th><fmt:message key="warranty.technician"/></th>
                            <th><fmt:message key="warranty.fee"/></th>
                            <th><fmt:message key="common.status"/></th>
                            <th><fmt:message key="warranty.createdAt"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="c" items="${result.items}">
                            <tr>
                                <td><a class="mono u" href="${ctx}/admin/warranty/view?id=${c.id}"><c:out value="${c.code}"/></a></td>
                                <td class="wrap-cell"><c:out value="${c.orderItem.productName}"/><br><span class="muted mono"><c:out value="${c.orderItem.order.code}"/></span></td>
                                <td><c:out value="${c.user.fullName}"/></td>
                                <td><fmt:message key="warranty.type.${c.type}"/></td>
                                <td class="mono"><c:choose><c:when test="${empty c.scheduledAt}"><span class="muted">—</span></c:when><c:otherwise><c:out value="${c.scheduledAtText}"/></c:otherwise></c:choose></td>
                                <td><c:choose><c:when test="${empty c.technician}"><span class="muted">—</span></c:when><c:otherwise><c:out value="${c.technician.fullName}"/></c:otherwise></c:choose></td>
                                <td><span class="tag ${c.paid ? 'blue' : ''}"><fmt:message key="${c.paid ? 'warranty.paid' : 'warranty.free'}"/></span></td>
                                <td><span class="st ${c.status == 'NEW' ? 'warning' : c.status == 'DONE' ? 'good' : c.status == 'REJECTED' ? 'critical' : c.status == 'CANCELLED' ? '' : 'info'}"><fmt:message key="warranty.status.${c.status}"/></span></td>
                                <td class="mono"><c:out value="${c.createdAtText}"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="9"><div class="empty"><b><fmt:message key="warranty.admin.empty"/></b></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/warranty">
                    <c:param name="q" value="${q}"/>
                    <c:param name="status" value="${status}"/>
                    <c:param name="type" value="${type}"/>
                    <c:param name="techId" value="${techId}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
