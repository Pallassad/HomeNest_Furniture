<%-- Danh mục sản phẩm 2 cấp (F2 – Nguyễn Văn Đăng). 04/12 (Claude): tách riêng khỏi thương hiệu / không gian.
     Bảng cây + form thêm; bấm Sửa thì form chuyển sang chế độ sửa (?id=).
     Xóa chỉ ADMIN: danh mục đã có sản phẩm thì EJB chỉ ẩn. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="catalog.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="catalog.crumb" var="crumb"/>
<c:set var="isAdmin" value="${sessionScope.currentUser.admin}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>
            <div class="ph">
                <div><h1><fmt:message key="catalog.categories"/></h1><p><fmt:message key="catalog.categories.note"/></p></div>
                <div class="ph-act"><a class="btn" href="${ctx}/admin/products"><svg class="ic"><use href="#i-package"/></svg><fmt:message key="common.products"/></a></div>
            </div>

            <%-- ================= DANH MỤC ================= --%>
            <c:set var="fv" value="${form}"/>
            <c:set var="fe" value="${errors}"/>
            <c:set var="editing" value="${not empty editId}"/>
            <div class="card form-card" id="category">
                <div class="tbl-wrap">
                    <table class="tbl inv-tree">
                        <thead><tr><th><fmt:message key="catalog.name"/></th><th>Slug</th><th class="right"><fmt:message key="catalog.sortOrder"/></th><th><fmt:message key="common.status"/></th><th class="act"></th></tr></thead>
                        <tbody>
                        <c:forEach var="r" items="${roots}">
                            <c:set var="c" value="${r}"/><%@ include file="_categoryRow.jspf" %>
                            <c:forEach var="c" items="${r.children}"><%@ include file="_categoryRow.jspf" %></c:forEach>
                        </c:forEach>
                        <c:if test="${empty roots}"><tr><td colspan="5"><div class="empty"><b><fmt:message key="catalog.empty"/></b></div></td></tr></c:if>
                        </tbody>
                    </table>
                </div>
                <form action="${ctx}${basePath}/save" method="post" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <c:if test="${editing}"><input type="hidden" name="id" value="${editId}"></c:if>
                    <section class="set">
                        <div><h3><fmt:message key="${editing ? 'catalog.editCategory' : 'catalog.addCategory'}"/></h3><p><fmt:message key="catalog.slugNote"/></p></div>
                        <div class="form">
                            <div class="fld">
                                <label for="cName"><fmt:message key="catalog.name"/> *</label>
                                <input type="text" id="cName" name="name" maxlength="100" class="inp ${not empty fe.name ? 'is-invalid' : ''}" value="<c:out value='${fv.name}'/>">
                                <span class="invalid-feedback"><c:out value="${fe.name}"/></span>
                            </div>
                            <div class="fld">
                                <label for="cParent"><fmt:message key="catalog.parent"/></label>
                                <select id="cParent" name="parentId" class="inp ${not empty fe.parentId ? 'is-invalid' : ''}">
                                    <option value=""><fmt:message key="catalog.noParent"/></option>
                                    <c:forEach var="r" items="${roots}">
                                        <c:if test="${not (editing and r.id == editId)}"><option value="${r.id}" ${fv.parentId == r.id ? 'selected' : ''}><c:out value="${r.name}"/></option></c:if>
                                    </c:forEach>
                                </select>
                                <span class="invalid-feedback"><c:out value="${fe.parentId}"/></span>
                            </div>
                            <div class="fld">
                                <label for="cSort"><fmt:message key="catalog.sortOrder"/></label>
                                <input type="number" id="cSort" name="sortOrder" min="0" class="inp ${not empty fe.sortOrder ? 'is-invalid' : ''}" value="<c:out value='${empty fv ? 0 : fv.sortOrder}'/>">
                                <span class="invalid-feedback"><c:out value="${fe.sortOrder}"/></span>
                            </div>
                            <div class="fld">
                                <label for="cStatus"><fmt:message key="common.status"/></label>
                                <select id="cStatus" name="status" class="inp">
                                    <c:forEach var="st" items="${['ACTIVE','HIDDEN']}"><option value="${st}" ${fv.status == st ? 'selected' : ''}><fmt:message key="catalog.status.${st}"/></option></c:forEach>
                                </select>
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
<c:if test="${not empty form}"><script>document.querySelector('#category form').scrollIntoView();</script></c:if>
</body>
</html>
