<%-- Không gian (F2 – Nguyễn Văn Đăng). 04/12 (Claude): tách thành trang riêng /admin/spaces.
     Bấm Sửa thì form chuyển sang chế độ sửa (?id=). Xóa chỉ ADMIN; không gian đang dùng thì báo lỗi.
     10/12 (@huy): tải ảnh từ máy, tô sáng dòng vừa lưu (?saved=), sửa nhãn ô ảnh. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="catalog.spaces.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="catalog.spaces" var="crumb"/>
<c:set var="isAdmin" value="${sessionScope.currentUser.admin}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>
            <div class="ph">
                <div><h1><fmt:message key="catalog.spaces"/></h1><p><fmt:message key="catalog.spaces.note"/></p></div>
                <div class="ph-act"><a class="btn" href="${ctx}/admin/products"><svg class="ic"><use href="#i-package"/></svg><fmt:message key="common.products"/></a></div>
            </div>

            <%-- ================= KHÔNG GIAN ================= --%>
            <c:set var="fv" value="${form}"/>
            <c:set var="fe" value="${errors}"/>
            <c:set var="editing" value="${not empty editId}"/>
            <div class="card form-card" id="space">
                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead><tr><th><fmt:message key="catalog.name"/></th><th><fmt:message key="catalog.group"/></th><th>Slug</th><th class="act"></th></tr></thead>
                        <tbody>
                        <c:forEach var="s" items="${spaces}">
                            <tr id="space-${s.id}" class="${param.saved == s.id.toString() ? 'is-saved' : ''}">
                                <td><div class="who-cell"><c:if test="${not empty s.imageUrl}"><img class="thumb img" src="${fn:startsWith(s.imageUrl, '/') ? ctx : ''}<c:out value='${s.imageUrl}'/>" alt="" loading="lazy"></c:if><b><c:out value="${s.name}"/></b></div></td>
                                <td><span class="tag"><fmt:message key="catalog.group.${s.spaceGroup}"/></span></td>
                                <td class="mono muted"><c:out value="${s.slug}"/></td>
                                <td class="act"><c:set var="rowType" value="space"/><c:set var="rowId" value="${s.id}"/><c:set var="rowName" value="${s.name}"/><%@ include file="/WEB-INF/views/admin/categories/_rowActions.jspf" %></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty spaces}"><tr><td colspan="4"><div class="empty"><b><fmt:message key="catalog.empty"/></b></div></td></tr></c:if>
                        </tbody>
                    </table>
                </div>
                <form action="${ctx}${basePath}/save?_csrf=${sessionScope.csrfToken}" method="post" enctype="multipart/form-data" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <c:if test="${editing}"><input type="hidden" name="id" value="${editId}"></c:if>
                    <section class="set">
                        <div><h3><fmt:message key="${editing ? 'catalog.editSpace' : 'catalog.addSpace'}"/></h3><p><fmt:message key="catalog.slugNote"/></p></div>
                        <div class="form">
                            <div class="fld">
                                <label for="sName"><fmt:message key="catalog.name"/> *</label>
                                <input type="text" id="sName" name="name" maxlength="100" class="inp ${not empty fe.name ? 'is-invalid' : ''}" value="<c:out value='${fv.name}'/>">
                                <span class="invalid-feedback"><c:out value="${fe.name}"/></span>
                            </div>
                            <div class="fld">
                                <label for="sGroup"><fmt:message key="catalog.group"/> *</label>
                                <select id="sGroup" name="spaceGroup" class="inp ${not empty fe.spaceGroup ? 'is-invalid' : ''}">
                                    <c:forEach var="g" items="${['HOME','OFFICE','RESTAURANT']}"><option value="${g}" ${fv.spaceGroup == g ? 'selected' : ''}><fmt:message key="catalog.group.${g}"/></option></c:forEach>
                                </select>
                                <span class="invalid-feedback"><c:out value="${fe.spaceGroup}"/></span>
                            </div>
                            <c:if test="${not empty fv.imageUrl}">
                                <div class="fld full"><img class="img-preview wide" src="${fn:startsWith(fv.imageUrl, '/') ? ctx : ''}<c:out value='${fv.imageUrl}'/>" alt=""></div>
                            </c:if>
                            <div class="fld full">
                                <label for="sFile"><fmt:message key="catalog.space.upload"/></label>
                                <input type="file" id="sFile" name="imageFile" accept="image/*" class="inp ${not empty fe.imageFile ? 'is-invalid' : ''}">
                                <span class="invalid-feedback"><c:out value="${fe.imageFile}"/></span>
                                <span class="hint"><fmt:message key="upload.hint"/></span>
                            </div>
                            <div class="fld full">
                                <label for="sImg"><fmt:message key="catalog.space.image"/></label>
                                <input type="text" id="sImg" name="imageUrl" maxlength="500" placeholder="<fmt:message key='catalog.space.imagePlaceholder'/>" class="inp ${not empty fe.imageUrl ? 'is-invalid' : ''}" value="<c:out value='${fv.imageUrl}'/>">
                                <span class="invalid-feedback"><c:out value="${fe.imageUrl}"/></span>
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
<c:if test="${not empty form}"><script>document.querySelector('#space form').scrollIntoView();</script></c:if>
</body>
</html>
