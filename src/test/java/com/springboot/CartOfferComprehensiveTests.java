package com.springboot;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.controller.ApplyOfferRequest;
import com.springboot.controller.ApplyOfferResponse;
import com.springboot.controller.OfferRequest;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest
public class CartOfferComprehensiveTests {

	private static final String BASE_URL = "http://localhost:9001";
	private static final String OFFER_ENDPOINT = BASE_URL + "/api/v1/offer";
	private static final String APPLY_OFFER_ENDPOINT = BASE_URL + "/api/v1/cart/apply_offer";
	
	private ObjectMapper mapper = new ObjectMapper();

	@Before
	public void setUp() {
		// Note: In a real scenario, you might want to clear offers between tests
		// For now, we'll use different restaurant_ids to avoid conflicts
	}

	// Helper method to add an offer
	private boolean addOffer(OfferRequest offerRequest) throws Exception {
		URL url = new URL(OFFER_ENDPOINT);
		HttpURLConnection con = (HttpURLConnection) url.openConnection();
		con.setRequestMethod("POST");
		con.setDoOutput(true);
		con.setRequestProperty("Content-Type", "application/json");

		String jsonPayload = mapper.writeValueAsString(offerRequest);
		OutputStream os = con.getOutputStream();
		os.write(jsonPayload.getBytes());
		os.flush();
		os.close();

		int responseCode = con.getResponseCode();
		if (responseCode == HttpURLConnection.HTTP_OK) {
			BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
			String inputLine;
			StringBuffer response = new StringBuffer();
			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();
			System.out.println("Add Offer Response: " + response.toString());
			return true;
		} else {
			System.out.println("Add Offer failed with code: " + responseCode);
			return false;
		}
	}

	// Helper method to apply an offer
	private ApplyOfferResponse applyOffer(ApplyOfferRequest request) throws Exception {
		URL url = new URL(APPLY_OFFER_ENDPOINT);
		HttpURLConnection con = (HttpURLConnection) url.openConnection();
		con.setRequestMethod("POST");
		con.setDoOutput(true);
		con.setRequestProperty("Content-Type", "application/json");

		String jsonPayload = mapper.writeValueAsString(request);
		OutputStream os = con.getOutputStream();
		os.write(jsonPayload.getBytes());
		os.flush();
		os.close();

		int responseCode = con.getResponseCode();
		if (responseCode == HttpURLConnection.HTTP_OK) {
			BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
			String inputLine;
			StringBuffer response = new StringBuffer();
			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();
			return mapper.readValue(response.toString(), ApplyOfferResponse.class);
		} else {
			throw new Exception("Apply Offer failed with code: " + responseCode);
		}
	}

	// ========== FLATX (Flat Amount Off) Tests ==========

	@Test
	public void testTC001_FLATX_Offer_For_P1_Segment() throws Exception {
		// Setup: Add FLATX offer of 10 for restaurant 1, segment p1
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		OfferRequest offerRequest = new OfferRequest(1, "FLATX", 10, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for user 1 (p1 segment), cart value 200
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(1);

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 190 (200 - 10)", 190, response.getCart_value());
		System.out.println("TC001 PASSED: FLATX offer for p1 segment");
	}

	@Test
	public void testTC002_FLATX_Offer_For_P2_Segment() throws Exception {
		// Setup: Add FLATX offer of 15 for restaurant 2, segment p2
		List<String> segments = new ArrayList<>();
		segments.add("p2");
		OfferRequest offerRequest = new OfferRequest(2, "FLATX", 15, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for user 2 (p2 segment), cart value 200
		// Note: This assumes user_id 2 returns p2 segment from mock server
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(2);
		applyRequest.setRestaurant_id(2);

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 185 (200 - 15)", 185, response.getCart_value());
		System.out.println("TC002 PASSED: FLATX offer for p2 segment");
	}

	@Test
	public void testTC003_FLATX_Offer_For_P3_Segment() throws Exception {
		// Setup: Add FLATX offer of 20 for restaurant 3, segment p3
		List<String> segments = new ArrayList<>();
		segments.add("p3");
		OfferRequest offerRequest = new OfferRequest(3, "FLATX", 20, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for user 3 (p3 segment), cart value 200
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(3);
		applyRequest.setRestaurant_id(3);

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 180 (200 - 20)", 180, response.getCart_value());
		System.out.println("TC003 PASSED: FLATX offer for p3 segment");
	}

	@Test
	public void testTC004_FLATX_Offer_CartValueLessThanDiscount() throws Exception {
		// Setup: Add FLATX offer of 50 for restaurant 4, segment p1
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		OfferRequest offerRequest = new OfferRequest(4, "FLATX", 50, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer with cart value 30 (less than discount)
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(30);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(4);

		ApplyOfferResponse response = applyOffer(applyRequest);
		// Note: Current implementation doesn't prevent negative values
		// This test documents current behavior
		int expectedValue = 30 - 50; // -20
		Assert.assertEquals("Cart value should be -20 (30 - 50)", expectedValue, response.getCart_value());
		System.out.println("TC004 PASSED: FLATX offer with cart value less than discount (current behavior allows negative)");
	}

	@Test
	public void testTC005_FLATX_Offer_MultipleSegments() throws Exception {
		// Setup: Add FLATX offer of 25 for restaurant 5, segments p1 and p2
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		segments.add("p2");
		OfferRequest offerRequest = new OfferRequest(5, "FLATX", 25, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for user 1 (p1 segment)
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(5);

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 175 (200 - 25)", 175, response.getCart_value());
		System.out.println("TC005 PASSED: FLATX offer with multiple segments");
	}

	// ========== FLAT% (Percentage Off) Tests ==========

	@Test
	public void testTC006_FLAT_Percent_Offer_For_P1_Segment() throws Exception {
		// Setup: Add FLAT% offer of 10% for restaurant 6, segment p1
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		OfferRequest offerRequest = new OfferRequest(6, "FLAT%", 10, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for user 1 (p1 segment), cart value 200
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(6);

		ApplyOfferResponse response = applyOffer(applyRequest);
		// 200 - (200 * 10 * 0.01) = 200 - 20 = 180
		Assert.assertEquals("Cart value should be 180 (200 - 10%)", 180, response.getCart_value());
		System.out.println("TC006 PASSED: FLAT% offer for p1 segment");
	}

	@Test
	public void testTC007_FLAT_Percent_Offer_For_P2_Segment() throws Exception {
		// Setup: Add FLAT% offer of 15% for restaurant 7, segment p2
		List<String> segments = new ArrayList<>();
		segments.add("p2");
		OfferRequest offerRequest = new OfferRequest(7, "FLAT%", 15, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for user 2 (p2 segment), cart value 200
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(2);
		applyRequest.setRestaurant_id(7);

		ApplyOfferResponse response = applyOffer(applyRequest);
		// 200 - (200 * 15 * 0.01) = 200 - 30 = 170
		Assert.assertEquals("Cart value should be 170 (200 - 15%)", 170, response.getCart_value());
		System.out.println("TC007 PASSED: FLAT% offer for p2 segment");
	}

	@Test
	public void testTC008_FLAT_Percent_Offer_For_P3_Segment() throws Exception {
		// Setup: Add FLAT% offer of 20% for restaurant 8, segment p3
		List<String> segments = new ArrayList<>();
		segments.add("p3");
		OfferRequest offerRequest = new OfferRequest(8, "FLAT%", 20, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for user 3 (p3 segment), cart value 200
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(3);
		applyRequest.setRestaurant_id(8);

		ApplyOfferResponse response = applyOffer(applyRequest);
		// 200 - (200 * 20 * 0.01) = 200 - 40 = 160
		Assert.assertEquals("Cart value should be 160 (200 - 20%)", 160, response.getCart_value());
		System.out.println("TC008 PASSED: FLAT% offer for p3 segment");
	}

	@Test
	public void testTC009_FLAT_Percent_Offer_100_Percent() throws Exception {
		// Setup: Add FLAT% offer of 100% for restaurant 9, segment p1
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		OfferRequest offerRequest = new OfferRequest(9, "FLAT%", 100, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for user 1 (p1 segment), cart value 200
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(9);

		ApplyOfferResponse response = applyOffer(applyRequest);
		// 200 - (200 * 100 * 0.01) = 200 - 200 = 0
		Assert.assertEquals("Cart value should be 0 (200 - 100%)", 0, response.getCart_value());
		System.out.println("TC009 PASSED: FLAT% offer with 100% discount");
	}

	// ========== Negative Test Cases ==========

	@Test
	public void testTC011_No_Offer_Exists_For_Restaurant() throws Exception {
		// Test: Apply offer for restaurant 100 (no offer exists)
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(100);

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should remain 200 (no offer)", 200, response.getCart_value());
		System.out.println("TC011 PASSED: No offer exists for restaurant");
	}

	@Test
	public void testTC012_Offer_Exists_But_Segment_Does_Not_Match() throws Exception {
		// Setup: Add FLATX offer of 10 for restaurant 10, segment p2
		List<String> segments = new ArrayList<>();
		segments.add("p2");
		OfferRequest offerRequest = new OfferRequest(10, "FLATX", 10, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for user 1 (p1 segment) - segment doesn't match
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1); // p1 segment
		applyRequest.setRestaurant_id(10); // offer is for p2

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should remain 200 (segment doesn't match)", 200, response.getCart_value());
		System.out.println("TC012 PASSED: Offer exists but segment doesn't match");
	}

	@Test
	public void testTC013_Offer_Exists_For_Different_Restaurant() throws Exception {
		// Setup: Add FLATX offer of 10 for restaurant 11, segment p1
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		OfferRequest offerRequest = new OfferRequest(11, "FLATX", 10, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer for restaurant 12 (different restaurant)
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(12); // Different restaurant

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should remain 200 (different restaurant)", 200, response.getCart_value());
		System.out.println("TC013 PASSED: Offer exists for different restaurant");
	}

	// ========== Multiple Offers Scenarios ==========

	@Test
	public void testTC015_Multiple_Offers_Same_Restaurant_Different_Segments() throws Exception {
		// Setup: Add FLATX offer of 10 for restaurant 13, segment p1
		List<String> segments1 = new ArrayList<>();
		segments1.add("p1");
		OfferRequest offerRequest1 = new OfferRequest(13, "FLATX", 10, segments1);
		boolean added1 = addOffer(offerRequest1);
		Assert.assertTrue("First offer should be added", added1);

		// Setup: Add FLATX offer of 20 for restaurant 13, segment p2
		List<String> segments2 = new ArrayList<>();
		segments2.add("p2");
		OfferRequest offerRequest2 = new OfferRequest(13, "FLATX", 20, segments2);
		boolean added2 = addOffer(offerRequest2);
		Assert.assertTrue("Second offer should be added", added2);

		// Test: Apply offer for user 1 (p1 segment) - should get 10 discount
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1); // p1 segment
		applyRequest.setRestaurant_id(13);

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 190 (200 - 10 for p1)", 190, response.getCart_value());
		System.out.println("TC015 PASSED: Multiple offers same restaurant different segments");
	}

	// ========== Edge Cases ==========

	@Test
	public void testTC018_Cart_Value_Is_Zero() throws Exception {
		// Setup: Add FLATX offer of 10 for restaurant 14, segment p1
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		OfferRequest offerRequest = new OfferRequest(14, "FLATX", 10, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer with cart value 0
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(0);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(14);

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be -10 (0 - 10)", -10, response.getCart_value());
		System.out.println("TC018 PASSED: Cart value is zero (current behavior allows negative)");
	}

	@Test
	public void testTC020_Very_Large_Cart_Value() throws Exception {
		// Setup: Add FLAT% offer of 10% for restaurant 15, segment p1
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		OfferRequest offerRequest = new OfferRequest(15, "FLAT%", 10, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Test: Apply offer with very large cart value
		int largeCartValue = 1000000;
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(largeCartValue);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(15);

		ApplyOfferResponse response = applyOffer(applyRequest);
		// 1000000 - (1000000 * 10 * 0.01) = 1000000 - 100000 = 900000
		Assert.assertEquals("Cart value should be 900000", 900000, response.getCart_value());
		System.out.println("TC020 PASSED: Very large cart value");
	}

	// ========== Integration Tests ==========

	@Test
	public void testTC022_End_To_End_Add_Then_Apply_Offer() throws Exception {
		// Step 1: Add offer
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		OfferRequest offerRequest = new OfferRequest(16, "FLATX", 25, segments);
		boolean added = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", added);

		// Step 2: Apply offer
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(16);

		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 175 (200 - 25)", 175, response.getCart_value());
		System.out.println("TC022 PASSED: End-to-end add then apply offer");
	}
}

