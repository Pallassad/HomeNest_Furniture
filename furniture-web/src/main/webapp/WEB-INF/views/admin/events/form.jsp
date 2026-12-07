<%-- Form thêm / sửa sự kiện vòng quay (chỉ ADMIN). Luôn có 8 dòng ô quà, dòng để trống bị bỏ qua.
     Ô quà để trống mã giảm giá = ô "Chúc may mắn lần sau". --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'events.form.editTitle' : 'events.form.addTitle'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.events" var="crumb"/>
<c:set var="crumbHref" value="/admin/events"/>
<fmt:message key="${isEdit ? 'events.admin.edit' : 'events.admin.add'}" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1>
                        <c:choose>
                            <c:when test="${isEdit}"><c:out value="${editing.title}"/></c:when>
                            <c:otherwise><fmt:message key="events.admin.add"/></c:otherwise>
                        </c:choose>
                    </h1>
                    <p><fmt:message key="events.form.intro"/></p>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/events"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="banners.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/events/${isEdit ? 'update' : 'create'}" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="events.form.info"/></h3><p><fmt:message key="events.form.infoNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="title"><fmt:message key="events.form.titleLabel"/></label>
                            <input type="text" id="title" name="title" maxlength="200"
                                   class="inp ${not empty errors.title ? 'is-invalid' : ''}" value="<c:out value='${form.title}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.title}"/></span>
                        </div>
                        <div class="fld full">
                            <label for="description"><fmt:message key="events.form.description"/></label>
                            <textarea id="description" name="description" maxlength="1000"
                                      class="inp ${not empty errors.description ? 'is-invalid' : ''}"><c:out value="${form.description}"/></textarea>
                            <span class="invalid-feedback"><c:out value="${errors.description}"/></span>
                        </div>
                        <div class="fld">
                            <label for="startAt"><fmt:message key="banners.form.start"/></label>
                            <input type="datetime-local" id="startAt" name="startAt"
                                   class="inp ${not empty errors.startAt ? 'is-invalid' : ''}" value="<c:out value='${form.startAt}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.startAt}"/></span>
                        </div>
                        <div class="fld">
                            <label for="endAt"><fmt:message key="banners.form.end"/></label>
                            <input type="datetime-local" id="endAt" name="endAt"
                                   class="inp ${not empty errors.endAt ? 'is-invalid' : ''}" value="<c:out value='${form.endAt}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.endAt}"/></span>
                        </div>
                        <div class="fld full">
                            <label class="check"><input type="checkbox" name="active" value="1" ${form.active ? 'checked' : ''}> <fmt:message key="events.form.active"/></label>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="events.form.prizes"/></h3><p><fmt:message key="events.form.prizesNote"/></p></div>
                    <div>
                        <c:if test="${not empty errors.prizes}"><div class="alert alert-danger" role="alert"><span><c:out value="${errors.prizes}"/></span></div></c:if>
                        <c:if test="${empty coupons}"><p class="muted"><fmt:message key="events.form.noCouponYet"/></p></c:if>
                        <table class="tbl">
                            <thead>
                            <tr>
                                <th class="num">#</th>
                                <th><fmt:message key="events.form.label"/></th>
                                <th><fmt:message key="events.form.coupon"/></th>
                                <th class="num"><fmt:message key="events.form.weight"/></th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="r" items="${form.prizeRows}" varStatus="st">
                                <tr>
                                    <td class="num mono">${st.count}</td>
                                    <td><input type="text" name="prizeLabel" maxlength="100" class="inp" aria-label="<fmt:message key='events.form.label'/> ${st.count}"
                                               placeholder="<fmt:message key='events.form.labelHint'/>" value="<c:out value='${r.label}'/>"></td>
                                    <td>
                                        <select name="prizeCoupon" class="inp" aria-label="<fmt:message key='events.form.coupon'/> ${st.count}">
                                            <option value=""><fmt:message key="events.form.noCoupon"/></option>
                                            <c:forEach var="c" items="${coupons}">
                                                <option value="${c.id}" ${r.couponId == c.id.toString() ? 'selected' : ''}><c:out value="${c.code}"/><c:if test="${not empty c.description}"> – <c:out value="${c.description}"/></c:if></option>
                                            </c:forEach>
                                        </select>
                                    </td>
                                    <td class="num"><input type="number" name="prizeWeight" min="1" max="1000" step="1" class="inp" style="width:90px"
                                               aria-label="<fmt:message key='events.form.weight'/> ${st.count}" value="<c:out value='${r.weight}'/>"></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                        <p class="muted" style="margin-top:8px"><fmt:message key="events.form.weightHint"/></p>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/events"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'banners.form.save' : 'events.form.create'}"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
