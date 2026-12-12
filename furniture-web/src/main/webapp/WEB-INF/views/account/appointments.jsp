<%-- Lịch hẹn của tôi (F11). Danh sách lấy theo mã người dùng trong SESSION.
     Lịch PENDING / CONFIRMED có nút Hủy: mở ra ô nhập lý do (bắt buộc), home.js hỏi lại trước khi gửi.
     Lịch PENDING có thêm nút Đổi giờ (lịch đã xác nhận thì khách gọi showroom để đổi). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="account.appts.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head acc-head-row">
            <div>
                <h1><fmt:message key="account.appts.heading"/></h1>
                <p class="grey"><fmt:message key="account.appts.lead"/></p>
            </div>
            <a href="${ctx}/appointments/new" class="btn btn-ink"><fmt:message key="account.appts.new"/></a>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:choose>
            <c:when test="${empty appointments}">
                <div class="acc-empty">
                    <b><fmt:message key="account.appts.empty"/></b>
                    <p class="grey"><fmt:message key="account.appts.emptyHint"/></p>
                    <a href="${ctx}/showrooms" class="btn btn-line"><fmt:message key="account.appts.browse"/></a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="appt-list">
                    <c:forEach var="a" items="${appointments}">
                        <article class="appt-card st-${a.status}">
                            <div class="appt-top">
                                <b class="mono"><c:out value="${a.code}"/></b>
                                <span class="appt-st"><fmt:message key="appt.status.${a.status}"/></span>
                            </div>
                            <dl class="appt-facts">
                                <div><dt><fmt:message key="appt.when"/></dt><dd><c:out value="${a.scheduledAtText}"/></dd></div>
                                <div><dt><fmt:message key="appt.type"/></dt><dd><fmt:message key="appt.type.${a.type}"/></dd></div>
                                <div class="wide"><dt><fmt:message key="appt.place"/></dt>
                                    <dd>
                                        <c:choose>
                                            <c:when test="${a.homeVisit}"><c:out value="${a.visitAddress}"/></c:when>
                                            <c:otherwise><c:out value="${a.showroom.name}"/>&#32;·&#32;<c:out value="${a.showroom.address}"/>, <c:out value="${a.showroom.province}"/></c:otherwise>
                                        </c:choose>
                                    </dd>
                                </div>
                                <c:if test="${not empty a.staff}">
                                    <div><dt><fmt:message key="appt.staff"/></dt><dd><c:out value="${a.staff.fullName}"/></dd></div>
                                </c:if>
                                <c:if test="${a.status == 'CANCELLED' and not empty a.cancelReason}">
                                    <div class="wide"><dt><fmt:message key="appt.cancelReason"/></dt><dd><c:out value="${a.cancelReason}"/></dd></div>
                                </c:if>
                            </dl>
                            <c:if test="${a.cancellable}">
                            <div class="appt-acts">
                                <c:if test="${a.status == 'PENDING'}">
                                    <details class="appt-resched">
                                        <summary class="u"><fmt:message key="appt.reschedule"/></summary>
                                        <form action="${ctx}/account/appointments/reschedule" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${a.id}">
                                            <div class="row2">
                                                <label class="small"><fmt:message key="appt.newDate"/>
                                                    <input type="date" name="date" class="input" required min="${todayIso}" max="${maxDateIso}" value="${a.scheduledDateIso}">
                                                </label>
                                                <label class="small"><fmt:message key="appt.newTime"/>
                                                    <input type="time" name="time" class="input" required step="900" value="${a.scheduledTimeIso}">
                                                </label>
                                            </div>
                                            <span class="small grey"><fmt:message key="appt.rescheduleHint"/></span>
                                            <button type="submit" class="btn btn-line"><fmt:message key="appt.rescheduleSubmit"/></button>
                                        </form>
                                    </details>
                                </c:if>
                                <details class="appt-cancel">
                                    <summary class="u"><fmt:message key="appt.cancel"/></summary>
                                    <form action="${ctx}/account/appointments/cancel" method="post">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${a.id}">
                                        <label for="reason${a.id}" class="small"><fmt:message key="appt.cancelReasonLabel"/></label>
                                        <textarea id="reason${a.id}" name="reason" rows="2" maxlength="500" required class="input ta"
                                                  placeholder="<fmt:message key='appt.cancelReasonPlaceholder'/>"></textarea>
                                        <button type="submit" class="btn btn-line appt-del"
                                                data-confirm="<fmt:message key='appt.confirmCancel'><fmt:param value='${fn:escapeXml(a.code)}'/></fmt:message>"><fmt:message key="appt.cancelSubmit"/></button>
                                    </form>
                                </details>
                            </div>
                            </c:if>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
