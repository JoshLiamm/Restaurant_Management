package services;

import dao.ReviewDAO;
import models.Review;

import java.util.List;

/**
 * Service xử lý nghiệp vụ liên quan đến đánh giá (review).
 */
public class ReviewService {
    private final ReviewDAO reviewDAO = new ReviewDAO();

    /**
     * Thêm đánh giá mới cho nhà hàng hoặc món ăn cụ thể.
     */
    public boolean addReview(int userId, Integer orderId, Integer menuItemId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            System.out.println("  [!] Điểm đánh giá phải từ 1 đến 5.");
            return false;
        }
        Review review = new Review(userId, orderId, menuItemId, rating, comment);
        return reviewDAO.insert(review);
    }

    /**
     * Lấy tất cả đánh giá.
     */
    public List<Review> getAllReviews() {
        return reviewDAO.findAll();
    }
}
