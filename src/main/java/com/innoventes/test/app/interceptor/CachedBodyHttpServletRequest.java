package com.innoventes.test.app.interceptor;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Request wrapper that serves a body held in memory instead of the original
 * request stream. It lets an interceptor hand a modified payload over to the
 * message converters, which is not possible with the one-shot stream exposed by
 * the container.
 */
public class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {

	private final byte[] body;

	public CachedBodyHttpServletRequest(HttpServletRequest request, byte[] body) {
		super(request);
		this.body = body == null ? new byte[0] : body;
	}

	@Override
	public ServletInputStream getInputStream() throws IOException {
		return new CachedBodyServletInputStream(body);
	}

	@Override
	public BufferedReader getReader() throws IOException {
		return new BufferedReader(new InputStreamReader(new ByteArrayInputStream(body), StandardCharsets.UTF_8));
	}

	@Override
	public int getContentLength() {
		return body.length;
	}

	@Override
	public long getContentLengthLong() {
		return body.length;
	}

	private static class CachedBodyServletInputStream extends ServletInputStream {

		private final ByteArrayInputStream inputStream;

		CachedBodyServletInputStream(byte[] body) {
			this.inputStream = new ByteArrayInputStream(body);
		}

		@Override
		public boolean isFinished() {
			return inputStream.available() == 0;
		}

		@Override
		public boolean isReady() {
			return true;
		}

		@Override
		public void setReadListener(ReadListener readListener) {
			throw new UnsupportedOperationException("Asynchronous reads are not supported on a cached request body");
		}

		@Override
		public int read() throws IOException {
			return inputStream.read();
		}

		@Override
		public int read(byte[] buffer, int offset, int length) throws IOException {
			return inputStream.read(buffer, offset, length);
		}

		@Override
		public int available() throws IOException {
			return inputStream.available();
		}
	}
}
