<%-- Thương hiệu (F2 – Nguyễn Văn Đăng). 04/12 (Claude): tách thành trang riêng /admin/brands.
     Bấm Sửa thì form chuyển sang chế độ sửa (?id=). Xóa chỉ ADMIN; thương hiệu đang dùng thì báo lỗi. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="catalog.brands.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="catalog.brands" var="crumb"/>
<c:set var="isAdmin" value="${sessionScope.currentUser.admin}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>
            <div class="ph">
                <div><h1><fmt:message key="catalog.brands"/></h1><p><fmt:message key="catalog.brands.note"/></p></div>
                <div class="ph-act"><a class="btn" href="${ctx}/admin/products"><svg class="ic"><use href="#i-package"/></svg><fmt:message key="common.products"/></a></div>
            </div>

            <%-- ================= THƯƠNG HIỆU ================= --%>
            <c:set var="fv" value="${form}"/>
            <c:set var="fe" value="${errors}"/>
            <c:set var="editing" value="${not empty editId}"/>
            <div class="card form-card" id="brand">
                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead><tr><th><fmt:message key="catalog.name"/></th><th><fmt:message key="catalog.description"/></th><th class="act"></th></tr></thead>
                        <tbody>
                        <c:forEach var="b" items="${brands}">
                            <tr>
                                <td>
                                    <div class="who-cell">
                                        <c:if test="${not empty b.logoUrl}"><img class="thumb img" src="${fn:startsWith(b.logoUrl, '/') ? ctx : ''}<c:out value='${b.logoUrl}'/>" alt="" loading="lazy"></c:if>
                                        <b><c:out value="${b.name}"/></b>
                                    </div>
                                </td>
                                <td class="wrap-cell muted"><c:out value="${empty b.description ? '—' : b.description}"/></td>
                                <td class="act"><c:set var="rowType" value="brand"/><c:set var="rowId" value="${b.id}"/><c:set var="rowName" value="${b.name}"/><%@ include file="/WEB-INF/views/admin/categories/_rowActions.jspf" %></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty brands}"><tr><td colspan="3"><div class="empty"><b><fmt:message key="catalog.empty"/></b></div></td></tr></c:if>
                        </tbody>
                    </table>
                </div>
                <form action="${ctx}${basePath}/save" method="post" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <c:if test="${editing}"><input type="hidden" name="id" value="${editId}"></c:if>
                    <section class="set">
                        <div><h3><fmt:message key="${editing ? 'catalog.editBrand' : 'catalog.addBrand'}"/></h3><p><fmt:message key="catalog.brandNote"/></p></div>
                        <div class="form">
                            <div class="fld">
                                <label for="bName"><fmt:message key="catalog.name"/> *</label>
                                <input type="text" id="bName" name="name" maxlength="100" class="inp ${not empty fe.name ? 'is-invalid' : ''}" value="<c:out value='${fv.name}'/>">
                                <span class="invalid-feedback"><c:out value="${fe.name}"/></span>
                            </div>
                            <div class="fld">
                                <label for="bLogo"><fmt:message key="catalog.logoUrl"/></label>
                                <input type="text" id="bLogo" name="logoUrl" maxlength="500" placeholder="<fmt:message key='showroom.form.imagePlaceholder'/>" class="inp ${not empty fe.logoUrl ? 'is-invalid' : ''}" value="<c:out value='${fv.logoUrl}'/>">
                                <span class="invalid-feedback"><c:out value="${fe.logoUrl}"/></span>
                            </div>
                            <div class="fld full">
                                <label for="bDesc"><fmt:message key="catalog.description"/></label>
                                <textarea id="bDesc" name="description" rows="2" maxlength="1000" class="inp ${not empty fe.description ? 'is-invalid' : ''}"><c:out value="${fv.description}"/></textarea>
                                <span class="invalid-feedback"><c:out value="${fe.description}"/></span>
                            </div>
                        </div>
                    </section>
                    <div class="form-actions">
                        <c:choose><c:when test="${editing}"><a class="btn ghost" href="${ctx}${basePath}"><fmt:message key="common.cancel"/></a></c:when><c:otherwise><span></span></c:otherwise></c:choose>
                        <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${editing ? 'showroom.form.save' : 'catalog.add'}"/></button>
                    </div>
                </form>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
<%-- Mở trang ở chế độ sửa / báo lỗi thì cuộn tới form --%>
<c:if test="${not empty form}"><script>document.querySelector('#brand form').scrollIntoView();</script></c:if>
</body>
</html>
