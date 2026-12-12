<%-- Đặt lịch hẹn (F11, UC11): xem tại showroom hoặc khảo sát tại nhà. Khách vãng lai cũng đặt được.
     Không có JS: hiện đủ cả 2 phần (showroom / địa chỉ), server kiểm tra lại mọi thứ.
     Có JS (appointment.js): ẩn phần không dùng, ẩn giờ ngoài giờ mở cửa của showroom đang chọn,
     chọn địa chỉ trong sổ địa chỉ thì điền vào ô địa chỉ. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="appt.new.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>
<c:set var="isHome" value="${form.type == 'HOME_VISIT'}"/>

<main class="wrap sr-page appt-page">
    <div class="acc-head">
        <a href="${ctx}/showrooms" class="u small"><fmt:message key="appt.new.back"/></a>
        <h1><fmt:message key="appt.new.heading"/></h1>
        <p class="grey"><fmt:message key="appt.new.lead"/></p>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="appt-layout">
        <form class="acc-card" id="apptForm" action="${ctx}/appointments/new" method="post" novalidate data-appt-form>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

            <fieldset class="appt-types">
                <legend><fmt:message key="appt.type"/></legend>
                <label class="appt-type">
                    <input type="radio" name="type" value="SHOWROOM" ${isHome ? '' : 'checked'}>
                    <span><b><fmt:message key="appt.type.SHOWROOM"/></b><small><fmt:message key="appt.type.SHOWROOM.hint"/></small></span>
                </label>
                <label class="appt-type">
                    <input type="radio" name="type" value="HOME_VISIT" ${isHome ? 'checked' : ''}>
                    <span><b><fmt:message key="appt.type.HOME_VISIT"/></b><small><fmt:message key="appt.type.HOME_VISIT.hint"/></small></span>
                </label>
                <span class="invalid-feedback"><c:out value="${errors.type}"/></span>
            </fieldset>

            <div class="fields">
                <div class="field full" data-for="SHOWROOM">
                    <label for="showroomId"><fmt:message key="appt.showroom"/></label>
                    <select id="showroomId" name="showroomId" class="input ${not empty errors.showroomId ? 'is-invalid' : ''}">
                        <option value=""><fmt:message key="appt.pickShowroom"/></option>
                        <c:forEach var="s" items="${showrooms}">
                            <option value="${s.id}" data-open="${s.openTime}" data-close="${s.closeTime}" ${s.id == form.showroomId ? 'selected' : ''}><c:out value="${s.name}"/> · <c:out value="${s.province}"/> (<c:out value="${s.hoursText}"/>)</option>
                        </c:forEach>
                    </select>
                    <span class="invalid-feedback"><c:out value="${errors.showroomId}"/></span>
                    <span class="hint"><fmt:message key="appt.slotHint"><fmt:param value="${maxPerSlot}"/></fmt:message></span>
                </div>

                <c:if test="${not empty savedAddresses}">
                    <div class="field full" data-for="HOME_VISIT">
                        <label for="savedAddress"><fmt:message key="appt.savedAddress"/></label>
                        <select id="savedAddress" class="input" data-fill-target="visitAddress">
                            <option value=""><fmt:message key="appt.pickSavedAddress"/></option>
                            <c:forEach var="ad" items="${savedAddresses}">
                                <option value="<c:out value='${ad.fullText}'/>"><c:out value="${ad.fullText}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </c:if>
                <div class="field full" data-for="HOME_VISIT">
                    <label for="visitAddress"><fmt:message key="appt.visitAddress"/></label>
                    <textarea id="visitAddress" name="visitAddress" rows="2" maxlength="500" autocomplete="street-address"
                              placeholder="<fmt:message key='appt.visitAddressPlaceholder'/>"
                              class="input ta ${not empty errors.visitAddress ? 'is-invalid' : ''}"><c:out value="${form.visitAddress}"/></textarea>
                    <span class="invalid-feedback"><c:out value="${errors.visitAddress}"/></span>
                </div>

                <div class="field">
                    <label for="date"><fmt:message key="appt.date"/></label>
                    <input type="date" id="date" name="date" min="${minDate}" max="${maxDate}"
                           class="input ${not empty errors.date ? 'is-invalid' : ''}" value="<c:out value='${form.date}'/>">
                    <span class="invalid-feedback"><c:out value="${errors.date}"/></span>
                </div>
                <div class="field">
                    <label for="time"><fmt:message key="appt.time"/></label>
                    <select id="time" name="time" class="input ${not empty errors.time ? 'is-invalid' : ''}">
                        <option value=""><fmt:message key="appt.pickTime"/></option>
                        <c:forEach var="t" items="${timeSlots}">
                            <option value="${t}" ${t == form.time ? 'selected' : ''}>${t}</option>
                        </c:forEach>
                    </select>
                    <span class="invalid-feedback"><c:out value="${errors.time}"/></span>
                </div>

                <div class="field">
                    <label for="contactName"><fmt:message key="appt.contactName"/></label>
                    <input type="text" id="contactName" name="contactName" maxlength="100" autocomplete="name"
                           class="input ${not empty errors.contactName ? 'is-invalid' : ''}" value="<c:out value='${form.contactName}'/>">
                    <span class="invalid-feedback"><c:out value="${errors.contactName}"/></span>
                </div>
                <div class="field">
                    <label for="phone"><fmt:message key="appt.phone"/></label>
                    <input type="tel" id="phone" name="phone" maxlength="20" autocomplete="tel" inputmode="tel" placeholder="0912 345 678"
                           class="input ${not empty errors.phone ? 'is-invalid' : ''}" value="<c:out value='${form.phone}'/>">
                    <span class="invalid-feedback"><c:out value="${errors.phone}"/></span>
                    <span class="hint"><fmt:message key="account.phoneHint"/></span>
                </div>

                <c:choose>
                    <c:when test="${empty sessionScope.currentUser}">
                        <div class="field full">
                            <label for="email"><fmt:message key="appt.email"/></label>
                            <input type="email" id="email" name="email" maxlength="255" autocomplete="email"
                                   class="input ${not empty errors.email ? 'is-invalid' : ''}" value="<c:out value='${form.email}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.email}"/></span>
                            <span class="hint"><fmt:message key="appt.emailHint"/></span>
                        </div>
                    </c:when>
                    <c:when test="${not empty accountEmail}">
                        <p class="field full hint"><fmt:message key="appt.emailAccount"><fmt:param value="${fn:escapeXml(accountEmail)}"/></fmt:message></p>
                    </c:when>
                </c:choose>

                <div class="field">
                    <label for="spaceGroup"><fmt:message key="appt.spaceGroup"/></label>
                    <select id="spaceGroup" name="spaceGroup" class="input ${not empty errors.spaceGroup ? 'is-invalid' : ''}">
                        <option value=""><fmt:message key="appt.space.none"/></option>
                        <c:forEach var="g" items="${['HOME','OFFICE','RESTAURANT']}">
                            <option value="${g}" ${g == form.spaceGroup ? 'selected' : ''}><fmt:message key="appt.space.${g}"/></option>
                        </c:forEach>
                    </select>
                    <span class="invalid-feedback"><c:out value="${errors.spaceGroup}"/></span>
                </div>
                <div class="field full">
                    <label for="note"><fmt:message key="appt.note"/></label>
                    <textarea id="note" name="note" rows="3" maxlength="1000"
                              placeholder="<fmt:message key='appt.notePlaceholder'/>"
                              class="input ta ${not empty errors.note ? 'is-invalid' : ''}"><c:out value="${form.note}"/></textarea>
                    <span class="invalid-feedback"><c:out value="${errors.note}"/></span>
                </div>
            </div>

            <div class="acc-actions">
                <button type="submit" class="btn btn-ink"><fmt:message key="appt.submit"/></button>
                <a href="${ctx}/showrooms" class="btn btn-line"><fmt:message key="common.cancel"/></a>
            </div>
        </form>

        <aside class="appt-aside">
            <h2><fmt:message key="appt.aside.title"/></h2>
            <ol>
                <li><fmt:message key="appt.aside.step1"/></li>
                <li><fmt:message key="appt.aside.step2"/></li>
                <li><fmt:message key="appt.aside.step3"/></li>
            </ol>
            <c:choose>
                <c:when test="${empty sessionScope.currentUser}">
                    <p class="grey small"><fmt:message key="appt.aside.guest"/>&#32;<a class="u" href="${ctx}/login?next=/appointments/new"><fmt:message key="common.signIn"/></a></p>
                </c:when>
                <c:otherwise>
                    <p class="grey small"><a class="u" href="${ctx}/account/appointments"><fmt:message key="appt.aside.mine"/></a></p>
                </c:otherwise>
            </c:choose>
        </aside>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/appointment.js"></script>
</body>
</html>
