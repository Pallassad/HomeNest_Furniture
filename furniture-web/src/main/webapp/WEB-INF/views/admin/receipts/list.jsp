<%-- Danh sách phiếu nhập kho (F4 – Nguyễn Văn Đăng). Tab lọc nhanh theo trạng thái, tìm theo mã phiếu / nhà cung cấp. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="receipt.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="receipt.crumb" var="crumb"/>
<c:set var="filtered" value="${not empty q or not empty supplierFilter}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="nav.stockReceipts"/></h1><p><fmt:message key="receipt.admin.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/suppliers"><svg class="ic"><use href="#i-factory"/></svg><fmt:message key="nav.suppliers"/></a>
                    <a class="btn pri" href="${ctx}/admin/stock-receipts/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="receipt.admin.add"/></a>
                </div>
            </div>

            <div class="card">
                <nav class="tabs" aria-label="<fmt:message key='users.quickFilters'/>">
                    <a class="tab ${empty statusFilter ? 'on' : ''}" href="${ctx}/admin/stock-receipts"><fmt:message key="users.all"/><span class="c">${empty counts.ALL ? 0 : counts.ALL}</span></a>
                    <c:forEach var="st" items="${['DRAFT','CONFIRMED','CANCELLED']}">
                        <a class="tab ${statusFilter == st ? 'on' : ''}" href="${ctx}/admin/stock-receipts?status=${st}"><fmt:message key="receipt.status.${st}"/><span class="c">${empty counts[st] ? 0 : counts[st]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/stock-receipts" role="search">
                    <c:if test="${not empty statusFilter}"><input type="hidden" name="status" value="<c:out value='${statusFilter}'/>"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="receipt.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='receipt.admin.searchPlaceholder'/>" value="<c:out value='${q}'/>">
                    </label>
                    <label class="sr-only" for="fSup"><fmt:message key="receipt.supplier"/></label>
                    <select class="inp fsel" id="fSup" name="supplierId">
                        <option value=""><fmt:message key="receipt.admin.allSuppliers"/></option>
                        <c:forEach var="s" items="${suppliers}"><option value="${s.id}" ${supplierFilter == s.id ? 'selected' : ''}><c:out value="${s.name}"/></option></c:forEach>
                    </select>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${filtered}"><a class="btn ghost" href="${ctx}/admin/stock-receipts"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="receipt.code"/></th>
                            <th><fmt:message key="receipt.supplier"/></th>
                            <th class="right"><fmt:message key="receipt.totalQty"/></th>
                            <th class="right"><fmt:message key="receipt.totalCost"/></th>
                            <th><fmt:message key="receipt.createdBy"/></th>
                            <th><fmt:message key="common.status"/></th>
                            <th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="r" items="${result.items}">
                            <tr>
                                <td><a class="mono" href="${ctx}/admin/stock-receipts/view?id=${r.id}"><b><c:out value="${r.code}"/></b></a><span class="inv-sub"><c:out value="${r.createdAtText}"/></span></td>
                                <td><c:out value="${r.supplier.name}"/></td>
                                <td class="right num">${r.totalQty}</td>
                                <td class="right num"><fmt:formatNumber value="${r.totalCost}" maxFractionDigits="0"/> ₫</td>
                                <td><c:out value="${r.createdBy.fullName}"/></td>
                                <td><span class="st ${r.status == 'CONFIRMED' ? 'good' : r.status == 'DRAFT' ? 'warning' : 'critical'}"><fmt:message key="receipt.status.${r.status}"/></span></td>
                                <td class="act">
                                    <div class="inv-actions" style="justify-content:flex-end">
                                        <a class="btn sm" href="${ctx}/admin/stock-receipts/view?id=${r.id}"><svg class="ic"><use href="#i-eye"/></svg><fmt:message key="receipt.admin.view"/></a>
                                        <a class="btn sm ghost" href="${ctx}/admin/stock-receipts/print?id=${r.id}" target="_blank" rel="noopener" title="<fmt:message key='receipt.print'/>"><svg class="ic"><use href="#i-download"/></svg><span class="sr-only"><fmt:message key="receipt.print"/></span></a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="7"><div class="empty"><b><fmt:message key="receipt.admin.empty"/></b><a class="u" href="${ctx}/admin/stock-receipts/new" style="color:var(--accent-ink)"><fmt:message key="receipt.admin.add"/></a></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/stock-receipts">
                    <c:param name="q" value="${q}"/>
                    <c:param name="status" value="${statusFilter}"/>
                    <c:param name="supplierId" value="${supplierFilter}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
