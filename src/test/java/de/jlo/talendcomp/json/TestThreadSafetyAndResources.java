package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.Test;

import de.jlo.talendcomp.json.streaming.JsonStreamParser;

public class TestThreadSafetyAndResources {

	@Test
	public void testJsonStringSuppressEmptyInParallel() throws Exception {
		final JsonDocument doc = new JsonDocument("{\"a\":null,\"b\":[],\"c\":1}");
		final String expectedAll = doc.getJsonString(false, false);
		final String expectedSuppressed = doc.getJsonString(false, true);
		assertNotEquals("test needs different outputs", expectedAll, expectedSuppressed);
		ExecutorService pool = Executors.newFixedThreadPool(4);
		try {
			List<Future<Integer>> results = new ArrayList<Future<Integer>>();
			for (int t = 0; t < 4; t++) {
				final boolean suppress = (t % 2 == 0);
				results.add(pool.submit(new Callable<Integer>() {
					@Override
					public Integer call() throws Exception {
						int wrong = 0;
						for (int i = 0; i < 20000; i++) {
							String actual = doc.getJsonString(false, suppress);
							if (actual.equals(suppress ? expectedSuppressed : expectedAll) == false) {
								wrong++;
							}
						}
						return wrong;
					}
				}));
			}
			for (Future<Integer> f : results) {
				assertEquals("wrong outputs because of the other threads", Integer.valueOf(0), f.get());
			}
		} finally {
			pool.shutdown();
		}
	}

	@Test
	public void testReplacedSchemaIsUsed() throws Exception {
		String id = "TestThreadSafetyAndResources.schema";
		JsonDocument doc = new JsonDocument("{}");
		JsonDocument.setJsonSchema(id, "{\"type\":\"object\",\"required\":[\"a\"]}");
		assertNotNull(doc.validate(id));
		// the compiled schema is cached, the same result again
		assertNotNull(doc.validate(id));
		JsonDocument.setJsonSchema(id, "{\"type\":\"object\"}");
		assertNull(doc.validate(id));
	}

	private static class TrackingInputStream extends ByteArrayInputStream {

		boolean closed = false;

		TrackingInputStream(String content) throws Exception {
			super(content.getBytes("UTF-8"));
		}

		@Override
		public void close() throws IOException {
			closed = true;
			super.close();
		}

	}

	private static JsonStreamParser createParser(TrackingInputStream in) throws Exception {
		JsonStreamParser p = new JsonStreamParser();
		p.setInputStream(in);
		p.setLoopPath("$[*]");
		p.addColumnAttrPath("id", "id");
		return p;
	}

	@Test
	public void testStreamClosedAtEnd() throws Exception {
		TrackingInputStream in = new TrackingInputStream("[{\"id\":1},{\"id\":2}]");
		JsonStreamParser p = createParser(in);
		int count = 0;
		while (p.next()) {
			count++;
		}
		assertEquals(2, count);
		assertTrue("stream must be closed at the end", in.closed);
		assertTrue(p.isClosed());
		// a further call does not fail
		assertFalse(p.next());
		p.close();
	}

	@Test
	public void testStreamClosedExplicitly() throws Exception {
		TrackingInputStream in = new TrackingInputStream("[{\"id\":1},{\"id\":2}]");
		JsonStreamParser p = createParser(in);
		assertTrue(p.next());
		assertFalse(in.closed);
		p.close();
		assertTrue(in.closed);
	}

	@Test
	public void testNewInputClosesPreviousAndStartsFresh() throws Exception {
		TrackingInputStream in1 = new TrackingInputStream("[{\"id\":1},{\"id\":2}]");
		JsonStreamParser p = createParser(in1);
		assertTrue(p.next());
		assertEquals("1", p.getValue("id"));
		TrackingInputStream in2 = new TrackingInputStream("[{\"id\":7}]");
		p.setInputStream(in2);
		assertTrue("previous input must be closed", in1.closed);
		assertTrue(p.next());
		assertEquals("7", p.getValue("id"));
		assertFalse(p.next());
		assertTrue(in2.closed);
	}

}
