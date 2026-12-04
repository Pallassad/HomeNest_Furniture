<%-- Danh sách nhà cung cấp (F3 – Nguyễn Văn Đăng). STAFF xem, thêm, sửa; ẩn / xóa chỉ ADMIN.
     Nhà cung cấp đã có phiếu nhập thì EJB chỉ ẩn, không xóa. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="supplier.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.suppliers" var="crumb"/>
<c:set var="filtered" value="${not empty q or not empty statusFilter}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="nav.suppliers"/></h1><p><fmt:message key="supplier.admin.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn pri" href="${ctx}/admin/suppliers/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="supplier.admin.add"/></a>
                </div>
            </div>

            <div class="card">
                <form class="toolbar" method="get" action="${ctx}/admin/suppliers" role="search">
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="supplier.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='supplier.admin.searchPlaceholder'/>" value="<c:out value='${q}'/>">
                    </label>
                    <label class="sr-only" for="fStatus"><fmt:message key="common.status"/></label>
                    <select class="inp fsel" id="fStatus" name="status">
                        <option value=""><fmt:message key="users.allStatuses"/></option>
                        <c:forEach var="st" items="${['ACTIVE','HIDDEN']}"><option value="${st}" ${statusFilter == st ? 'selected' : ''}><fmt:message key="supplier.status.${st}"/></option></c:forEach>
                    </select>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${filtered}"><a class="btn ghost" href="${ctx}/admin/suppliers"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="supplier.name"/></th>
                            <th><fmt:message key="supplier.contact"/></th>
                            <th><fmt:message key="supplier.address"/></th>
                            <th><fmt:message key="common.status"/></th>
                            <th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="s" items="${result.items}">
                            <c:set var="active" value="${s.status == 'ACTIVE'}"/>
                            <tr class="${active ? '' : 'locked'}">
                                <td><b><a href="${ctx}/admin/suppliers/edit?id=${s.id}"><c:out value="${s.name}"/></a></b></td>
                                <td>
                                    <c:out value="${empty s.contactName ? '—' : s.contactName}"/>
                                    <c:if test="${not empty s.phone}"><span class="inv-sub mono"><c:out value="${s.phone}"/></span></c:if>
                                    <c:if test="${not empty s.email}"><span class="inv-sub"><c:out value="${s.email}"/></span></c:if>
                                </td>
                                <td class="wrap-cell"><c:out value="${empty s.address ? '—' : s.address}"/></td>
                                <td><span class="st ${active ? 'good' : 'warning'}"><fmt:message key="supplier.status.${s.status}"/></span></td>
                                <td class="act">
                                    <button type="button" class="row-btn" data-pop="sMenu${s.id}" aria-label="<fmt:message key='users.actionsFor'><fmt:param value='${s.name}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                    <div class="pop" id="sMenu${s.id}">
                                        <a href="${ctx}/admin/suppliers/edit?id=${s.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="product.admin.edit"/></a>
                                        <a href="${ctx}/admin/stock-receipts?supplierId=${s.id}"><svg class="ic"><use href="#i-warehouse"/></svg><fmt:message key="supplier.admin.viewReceipts"/></a>
                                        <c:if test="${active}"><a href="${ctx}/admin/stock-receipts/new?supplierId=${s.id}"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="receipt.admin.add"/></a></c:if>
                                        <c:if test="${sessionScope.currentUser.admin}">
                                            <form action="${ctx}/admin/suppliers/toggle" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${s.id}">
                                                <button type="submit"><svg class="ic"><use href="#i-${active ? 'lock' : 'lock-open'}"/></svg><fmt:message key="${active ? 'common.hide' : 'common.show'}"/></button>
                                            </form>
                                            <hr>
                                            <form action="${ctx}/admin/suppliers/delete" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${s.id}">
                                                <button type="submit" class="danger"
                                                        data-confirm="<fmt:message key='supplier.confirmDelete.title'><fmt:param value='${s.name}'/></fmt:message>|<fmt:message key='supplier.confirmDelete.msg'/>"
                                                        data-confirm-ok="<fmt:message key='catalog.delete'/>">
                                                    <svg class="ic"><use href="#i-x"/></svg><fmt:message key="catalog.delete"/>
                                                </button>
                                            </form>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="5"><div class="empty"><b><fmt:message key="supplier.admin.empty"/></b><a class="u" href="${ctx}/admin/suppliers/new" style="color:var(--accent-ink)"><fmt:message key="supplier.admin.add"/></a></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/suppliers">
                    <c:param name="q" value="${q}"/>
                    <c:param name="status" value="${statusFilter}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
