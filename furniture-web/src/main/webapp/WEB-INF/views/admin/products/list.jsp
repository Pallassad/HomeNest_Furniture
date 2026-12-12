<%-- Danh sách sản phẩm (F2 – Nguyễn Văn Đăng). Tìm theo tên / slug / SKU, lọc danh mục (gồm danh mục con) và trạng thái.
     Xóa chỉ ADMIN; sản phẩm đã có biến thể thì EJB chỉ ẩn.
     10/12 (@huy): tên / mã người dùng nhập trong fmt:param bọc fn:escapeXml (chống XSS). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="product.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.products" var="crumb"/>
<c:set var="filtered" value="${not empty q or not empty categoryFilter or not empty statusFilter}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="common.products"/></h1><p><fmt:message key="product.admin.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/categories"><svg class="ic"><use href="#i-folder-tree"/></svg><fmt:message key="catalog.categories"/></a>
                    <a class="btn pri" href="${ctx}/admin/products/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="product.admin.add"/></a>
                </div>
            </div>

            <div class="card">
                <form class="toolbar" method="get" action="${ctx}/admin/products" role="search">
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="product.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='product.admin.searchPlaceholder'/>" value="<c:out value='${q}'/>">
                    </label>
                    <label class="sr-only" for="fCat"><fmt:message key="product.category"/></label>
                    <select class="inp fsel" id="fCat" name="categoryId">
                        <option value=""><fmt:message key="product.admin.allCategories"/></option>
                        <c:forEach var="r" items="${categories}">
                            <option value="${r.id}" ${categoryFilter == r.id ? 'selected' : ''}><c:out value="${r.name}"/></option>
                            <c:forEach var="ch" items="${r.children}">
                                <option value="${ch.id}" ${categoryFilter == ch.id ? 'selected' : ''}>&#160;&#160;└ <c:out value="${ch.name}"/></option>
                            </c:forEach>
                        </c:forEach>
                    </select>
                    <label class="sr-only" for="fStatus"><fmt:message key="common.status"/></label>
                    <select class="inp fsel" id="fStatus" name="status">
                        <option value=""><fmt:message key="users.allStatuses"/></option>
                        <c:forEach var="st" items="${['ACTIVE','HIDDEN']}"><option value="${st}" ${statusFilter == st ? 'selected' : ''}><fmt:message key="catalog.status.${st}"/></option></c:forEach>
                    </select>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${filtered}"><a class="btn ghost" href="${ctx}/admin/products"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="common.products"/></th>
                            <th><fmt:message key="product.category"/></th>
                            <th class="right"><fmt:message key="product.price"/></th>
                            <th class="right"><fmt:message key="product.stock"/></th>
                            <th class="right"><fmt:message key="product.variants"/></th>
                            <th><fmt:message key="common.status"/></th>
                            <th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${result.items}">
                            <tr class="${p.active ? '' : 'locked'}">
                                <td>
                                    <div class="who-cell">
                                        <c:choose>
                                            <c:when test="${not empty p.primaryImageUrl}"><img class="thumb img" src="${fn:startsWith(p.primaryImageUrl, '/') ? ctx : ''}<c:out value='${p.primaryImageUrl}'/>" alt="" loading="lazy"></c:when>
                                            <c:otherwise><div class="thumb" style="background:var(--bg)"><svg class="ic"><use href="#i-package"/></svg></div></c:otherwise>
                                        </c:choose>
                                        <div><b><a href="${ctx}/admin/products/edit?id=${p.id}"><c:out value="${p.name}"/></a></b><span class="mono"><c:out value="${p.slug}"/></span></div>
                                    </div>
                                </td>
                                <td><c:if test="${not empty p.category.parent}"><span class="inv-sub"><c:out value="${p.category.parent.name}"/></span></c:if><c:out value="${p.category.name}"/></td>
                                <td class="right num">
                                    <c:choose>
                                        <c:when test="${empty p.minPrice}"><span class="muted">—</span></c:when>
                                        <c:when test="${p.minPrice == p.maxPrice}"><fmt:formatNumber value="${p.minPrice}" maxFractionDigits="0"/> ₫</c:when>
                                        <c:otherwise><fmt:formatNumber value="${p.minPrice}" maxFractionDigits="0"/> – <fmt:formatNumber value="${p.maxPrice}" maxFractionDigits="0"/> ₫</c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="right num ${p.totalStock == 0 ? 'low' : ''}">${p.totalStock}</td>
                                <td class="right num">${fn:length(p.variants)}</td>
                                <td><span class="st ${p.active ? 'good' : 'warning'}"><fmt:message key="catalog.status.${p.status}"/></span></td>
                                <td class="act">
                                    <button type="button" class="row-btn" data-pop="pMenu${p.id}" aria-label="<fmt:message key='users.actionsFor'><fmt:param value='${fn:escapeXml(p.name)}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                    <div class="pop" id="pMenu${p.id}">
                                        <a href="${ctx}/admin/products/edit?id=${p.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="product.admin.edit"/></a>
                                        <form action="${ctx}/admin/products/toggle" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${p.id}">
                                            <button type="submit"><svg class="ic"><use href="#i-${p.active ? 'lock' : 'lock-open'}"/></svg><fmt:message key="${p.active ? 'product.admin.hide' : 'product.admin.show'}"/></button>
                                        </form>
                                        <c:if test="${sessionScope.currentUser.admin}">
                                            <hr>
                                            <form action="${ctx}/admin/products/delete" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${p.id}">
                                                <button type="submit" class="danger"
                                                        data-confirm="<fmt:message key='product.confirmDelete.title'><fmt:param value='${fn:escapeXml(p.name)}'/></fmt:message>|<fmt:message key='product.confirmDelete.msg'/>"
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
                            <tr><td colspan="7"><div class="empty"><b><fmt:message key="product.admin.empty"/></b><a class="u" href="${ctx}/admin/products/new" style="color:var(--accent-ink)"><fmt:message key="product.admin.add"/></a></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/products">
                    <c:param name="q" value="${q}"/>
                    <c:param name="categoryId" value="${categoryFilter}"/>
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
