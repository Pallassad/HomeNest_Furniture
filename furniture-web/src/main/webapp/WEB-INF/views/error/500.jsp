<%@ page isErrorPage="true" %>
<%-- Ghi lỗi thật vào server.log (web.xml bắt mọi Throwable nên GlassFish không tự ghi).
     Người dùng chỉ thấy trang báo lỗi, không thấy chi tiết. --%>
<%
	Throwable err = (Throwable) request.getAttribute("jakarta.servlet.error.exception");
	if (err == null) {
		err = exception;
	}
	String where = "HomeNest 500 tai "
			+ request.getAttribute("jakarta.servlet.error.request_uri");
	if (err != null) {
		application.log(where, err);
	} else {
		application.log(where + " (khong co exception, status "
				+ request.getAttribute("jakarta.servlet.error.status_code") + ")");
	}
%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="error.500.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<div class="error-page">
    <header class="header"><div class="wrap header-row"><span></span><a class="logo" href="${ctx}/">Homenest<span></span></a><span class="err-lang"><%@ include file="/WEB-INF/views/common/lang-switch.jspf" %></span></div></header>
    <div class="error-body">
        <main class="error-copy">
            <div class="error-code">500</div>
            <h1><fmt:message key="error.500.heading"/></h1>
            <p><fmt:message key="error.500.desc"/></p>
            <%-- Chi tiết lỗi chỉ ghi vào server.log của GlassFish, không hiện cho người dùng --%>
            <div style="display:flex;gap:10px;flex-wrap:wrap">
                <a href="${ctx}/" class="btn btn-ink"><fmt:message key="error.backHome"/></a>
            </div>
        </main>
        <div class="error-art" style="background:#2f5a4b" aria-hidden="true">
            <svg viewBox="0 0 600 600" preserveAspectRatio="xMidYMid slice">
                <rect width="600" height="600" fill="#2f5a4b"/><rect y="440" width="600" height="160" fill="#000" opacity=".08"/>
                <use href="#floorlamp" x="170" y="140" width="260" height="360" style="--c1:#f1cfc4"/>
            </svg>
        </div>
    </div>
</div>
</body>
</html>
