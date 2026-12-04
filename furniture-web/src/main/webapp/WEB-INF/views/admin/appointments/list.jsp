<%-- Danh sách lịch hẹn (F11, STAFF + ADMIN): tab theo trạng thái, lọc, phân trang.
     Bấm vào mã lịch để mở trang chi tiết và xử lý (xác nhận, hoàn tất, hủy). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="appt.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="appt.admin.crumb" var="crumb"/>
<c:set var="total" value="${counts.PENDING + counts.CONFIRMED + counts.COMPLETED + counts.CANCELLED}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="appt.admin.crumb"/></h1><p><fmt:message key="appt.admin.intro"/></p></div>
                <c:if test="${sessionScope.currentUser.admin}">
                    <div class="ph-act">
                        <a class="btn" href="${ctx}/admin/showrooms"><svg class="ic"><use href="#i-store"/></svg><fmt:message key="showroom.admin.crumb"/></a>
                    </div>
                </c:if>
            </div>

            <div class="card">
                <nav class="tabs" aria-label="<fmt:message key='appt.admin.quickFilters'/>">
                    <a class="tab ${not filter.active ? 'on' : ''}" href="${ctx}/admin/appointments"><fmt:message key="appt.admin.all"/><span class="c">${total}</span></a>
                    <c:forEach var="s" items="${statuses}">
                        <a class="tab ${filter.status == s ? 'on' : ''}" href="${ctx}/admin/appointments?status=${s}"><fmt:message key="appt.status.${s}"/><span class="c">${counts[s]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/appointments" role="search">
                    <c:if test="${not empty filter.status}"><input type="hidden" name="status" value="${filter.status}"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="appt.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='appt.admin.searchPlaceholder'/>" value="<c:out value='${filter.keyword}'/>">
                    </label>
                    <label class="sr-only" for="fType"><fmt:message key="appt.type"/></label>
                    <select class="inp fsel" id="fType" name="type">
                        <option value=""><fmt:message key="appt.admin.allTypes"/></option>
                        <c:forEach var="t" items="${['SHOWROOM','HOME_VISIT']}"><option value="${t}" ${filter.type == t ? 'selected' : ''}><fmt:message key="appt.type.${t}"/></option></c:forEach>
                    </select>
                    <label class="sr-only" for="fShowroom"><fmt:message key="appt.showroom"/></label>
                    <select class="inp fsel" id="fShowroom" name="showroomId">
                        <option value=""><fmt:message key="appt.admin.allShowrooms"/></option>
                        <c:forEach var="sr" items="${showrooms}"><option value="${sr.id}" ${filter.showroomId == sr.id ? 'selected' : ''}><c:out value="${sr.name}"/></option></c:forEach>
                    </select>
                    <label class="sr-only" for="fStaff"><fmt:message key="appt.staff"/></label>
                    <select class="inp fsel" id="fStaff" name="staffId">
                        <option value=""><fmt:message key="appt.admin.allStaff"/></option>
                        <c:forEach var="u" items="${staffList}"><option value="${u.id}" ${filter.staffId == u.id ? 'selected' : ''}><c:out value="${u.fullName}"/></option></c:forEach>
                    </select>
                    <label class="fdate"><span><fmt:message key="appt.admin.from"/></span><input type="date" class="inp" name="from" value="${filter.from}"></label>
                    <label class="fdate"><span><fmt:message key="appt.admin.to"/></span><input type="date" class="inp" name="to" value="${filter.to}"></label>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${filter.active}"><a class="btn ghost" href="${ctx}/admin/appointments"><fmt:message key="users.clearFilters"/></a></c:if>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="appt.code"/></th>
                            <th><fmt:message key="appt.when"/></th>
                            <th><fmt:message key="appt.contact"/></th>
                            <th><fmt:message key="appt.place"/></th>
                            <th><fmt:message key="appt.staff"/></th>
                            <th><fmt:message key="common.status"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="a" items="${result.items}">
                            <tr>
                                <td><a class="mono u" href="${ctx}/admin/appointments/view?id=${a.id}"><c:out value="${a.code}"/></a></td>
                                <td class="mono"><c:out value="${a.scheduledAtText}"/></td>
                                <td><b><c:out value="${a.contactName}"/></b><br><span class="muted mono"><c:out value="${a.phone}"/></span></td>
                                <td class="wrap-cell">
                                    <span class="tag ${a.homeVisit ? 'blue' : ''}"><fmt:message key="appt.type.${a.type}"/></span>
                                    <span class="place"><c:out value="${a.homeVisit ? a.visitAddress : a.showroom.name}"/></span>
                                </td>
                                <td><c:choose><c:when test="${empty a.staff}"><span class="muted">—</span></c:when><c:otherwise><c:out value="${a.staff.fullName}"/></c:otherwise></c:choose></td>
                                <td><span class="st ${a.status == 'PENDING' ? 'warning' : a.status == 'CONFIRMED' ? 'info' : a.status == 'COMPLETED' ? 'good' : 'critical'}"><fmt:message key="appt.status.${a.status}"/></span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="6"><div class="empty"><b><fmt:message key="appt.admin.empty"/></b><c:if test="${filter.active}"><a class="u" href="${ctx}/admin/appointments" style="color:var(--accent-ink)"><fmt:message key="users.viewFullList"/></a></c:if></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <div class="tfoot">
                    <span>
                        <c:choose>
                            <c:when test="${result.total == 0}"><fmt:message key="users.noResults"/></c:when>
                            <c:otherwise><fmt:message key="users.showing"><fmt:param value="${result.offset + 1}"/><fmt:param value="${result.offset + fn:length(result.items)}"/><fmt:param value="${result.total}"/></fmt:message></c:otherwise>
                        </c:choose>
                    </span>
                    <c:if test="${result.totalPages > 1}">
                        <c:url var="baseUrl" value="/admin/appointments">
                            <c:param name="q" value="${filter.keyword}"/>
                            <c:param name="status" value="${filter.status}"/>
                            <c:param name="type" value="${filter.type}"/>
                            <c:param name="showroomId" value="${filter.showroomId}"/>
                            <c:param name="staffId" value="${filter.staffId}"/>
                            <c:param name="from" value="${filter.from}"/>
                            <c:param name="to" value="${filter.to}"/>
                        </c:url>
                        <nav class="pager" aria-label="<fmt:message key='users.pagination'/>">
                            <c:choose>
                                <c:when test="${result.hasPrev}"><a class="pg" href="${baseUrl}&amp;page=${result.page - 1}" aria-label="<fmt:message key='users.previousPage'/>">‹</a></c:when>
                                <c:otherwise><span class="pg off">‹</span></c:otherwise>
                            </c:choose>
                            <c:forEach var="p" begin="1" end="${result.totalPages}">
                                <c:choose>
                                    <c:when test="${p == result.page}"><span class="pg on" aria-current="page">${p}</span></c:when>
                                    <c:otherwise><a class="pg" href="${baseUrl}&amp;page=${p}">${p}</a></c:otherwise>
                                </c:choose>
                            </c:forEach>
                            <c:choose>
                                <c:when test="${result.hasNext}"><a class="pg" href="${baseUrl}&amp;page=${result.page + 1}" aria-label="<fmt:message key='appt.admin.nextPage'/>">›</a></c:when>
                                <c:otherwise><span class="pg off">›</span></c:otherwise>
                            </c:choose>
                        </nav>
                    </c:if>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
