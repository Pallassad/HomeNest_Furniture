<%-- Form thêm / sửa showroom (F11, UC29, chỉ ADMIN). Tỉnh/thành chọn từ danh mục VnAdmin (34 tỉnh). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'showroom.form.editTitle' : 'showroom.form.addTitle'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="showroom.admin.crumb" var="crumb"/>
<c:set var="crumbHref" value="/admin/showrooms"/>
<fmt:message key="${isEdit ? 'showroom.form.crumbEdit' : 'showroom.form.crumbAdd'}" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1>
                        <c:choose>
                            <c:when test="${isEdit}"><c:out value="${editing.name}"/></c:when>
                            <c:otherwise><fmt:message key="showroom.admin.add"/></c:otherwise>
                        </c:choose>
                    </h1>
                    <c:choose>
                        <c:when test="${isEdit}"><p><fmt:message key="showroom.form.apptCount"><fmt:param value="${apptCount}"/></fmt:message></p></c:when>
                        <c:otherwise><p><fmt:message key="showroom.form.intro"/></p></c:otherwise>
                    </c:choose>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/showrooms"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/showrooms/${isEdit ? 'update' : 'create'}" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="showroom.form.info"/></h3><p><fmt:message key="showroom.form.infoNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="name"><fmt:message key="showroom.form.name"/></label>
                            <input type="text" id="name" name="name" maxlength="150"
                                   class="inp ${not empty errors.name ? 'is-invalid' : ''}" value="<c:out value='${form.name}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.name}"/></span>
                        </div>
                        <div class="fld">
                            <label for="province"><fmt:message key="showroom.form.province"/></label>
                            <select id="province" name="province" class="inp ${not empty errors.province ? 'is-invalid' : ''}">
                                <option value=""><fmt:message key="account.address.pickProvince"/></option>
                                <c:forEach var="p" items="${provinces}">
                                    <option value="<c:out value='${p}'/>" ${p == form.province ? 'selected' : ''}><c:out value="${p}"/></option>
                                </c:forEach>
                            </select>
                            <span class="invalid-feedback"><c:out value="${errors.province}"/></span>
                        </div>
                        <div class="fld">
                            <label for="phone"><fmt:message key="showroom.form.phone"/></label>
                            <input type="tel" id="phone" name="phone" maxlength="15" inputmode="tel"
                                   class="inp ${not empty errors.phone ? 'is-invalid' : ''}" value="<c:out value='${form.phone}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.phone}"/></span>
                            <span class="hint"><fmt:message key="showroom.form.phoneHint"/></span>
                        </div>
                        <div class="fld full">
                            <label for="address"><fmt:message key="showroom.form.address"/></label>
                            <input type="text" id="address" name="address" maxlength="255"
                                   class="inp ${not empty errors.address ? 'is-invalid' : ''}" value="<c:out value='${form.address}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.address}"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="showroom.form.hours"/></h3><p><fmt:message key="showroom.form.hoursNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="openTime"><fmt:message key="showroom.form.open"/></label>
                            <input type="time" id="openTime" name="openTime" step="900"
                                   class="inp ${not empty errors.openTime ? 'is-invalid' : ''}" value="<c:out value='${form.openTime}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.openTime}"/></span>
                        </div>
                        <div class="fld">
                            <label for="closeTime"><fmt:message key="showroom.form.close"/></label>
                            <input type="time" id="closeTime" name="closeTime" step="900"
                                   class="inp ${not empty errors.closeTime ? 'is-invalid' : ''}" value="<c:out value='${form.closeTime}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.closeTime}"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="showroom.form.links"/></h3><p><fmt:message key="showroom.form.linksNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="mapUrl"><fmt:message key="showroom.form.mapUrl"/></label>
                            <input type="url" id="mapUrl" name="mapUrl" maxlength="500" placeholder="https://maps.app.goo.gl/..."
                                   class="inp ${not empty errors.mapUrl ? 'is-invalid' : ''}" value="<c:out value='${form.mapUrl}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.mapUrl}"/></span>
                        </div>
                        <div class="fld full">
                            <label for="imageUrl"><fmt:message key="showroom.form.imageUrl"/></label>
                            <input type="text" id="imageUrl" name="imageUrl" maxlength="500" placeholder="<fmt:message key='showroom.form.imagePlaceholder'/>"
                                   class="inp ${not empty errors.imageUrl ? 'is-invalid' : ''}" value="<c:out value='${form.imageUrl}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.imageUrl}"/></span>
                        </div>
                        <div class="fld">
                            <label for="status"><fmt:message key="common.status"/></label>
                            <select id="status" name="status" class="inp">
                                <c:forEach var="st" items="${['ACTIVE','HIDDEN']}">
                                    <option value="${st}" ${form.status == st ? 'selected' : ''}><fmt:message key="showroom.status.${st}"/></option>
                                </c:forEach>
                            </select>
                            <span class="hint"><fmt:message key="showroom.form.statusHint"/></span>
                        </div>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/showrooms"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'showroom.form.save' : 'showroom.form.create'}"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
