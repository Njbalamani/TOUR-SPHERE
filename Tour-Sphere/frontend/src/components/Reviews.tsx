import { useState } from "react";
import { api } from "../lib/api";
import { formatDateTime } from "../lib/format";
import type { ReviewTargetType } from "../lib/types";
import { useAuth } from "../context/AuthContext";
import { useApi } from "../hooks/useApi";
import { EmptyState, ErrorBox, Spinner, StarRating } from "./ui";

export default function Reviews({ targetType, targetId }: { targetType: ReviewTargetType; targetId: number }) {
  const { isAuthenticated } = useAuth();
  const reviews = useApi(() => api.reviews(targetType, targetId), [targetType, targetId]);
  const summary = useApi(() => api.reviewSummary(targetType, targetId), [targetType, targetId]);

  const [rating, setRating] = useState(5);
  const [title, setTitle] = useState("");
  const [comment, setComment] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [submitted, setSubmitted] = useState(false);

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    setSubmitting(true);
    setFormError(null);
    try {
      await api.createReview({ targetType, targetId, rating, title: title || undefined, comment });
      setTitle("");
      setComment("");
      setRating(5);
      setSubmitted(true);
      reviews.reload();
      summary.reload();
    } catch (err) {
      setFormError(err instanceof Error ? err.message : "Could not submit review");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="section">
      <div className="section-head">
        <h2>Reviews</h2>
        {summary.data ? (
          <div className="row-gap">
            <StarRating value={summary.data.averageRating} />
            <span className="muted">({summary.data.count} reviews)</span>
          </div>
        ) : null}
      </div>

      {reviews.loading ? <Spinner /> : null}
      {reviews.error ? <ErrorBox message={reviews.error} /> : null}
      {reviews.data && reviews.data.length === 0 ? <EmptyState title="No reviews yet">Be the first to share your experience.</EmptyState> : null}

      <div className="review-list">
        {reviews.data?.map((review) => (
          <article key={review.id} className="review">
            <div className="row-gap between">
              <strong>{review.title || "Review"}</strong>
              <StarRating value={review.rating} />
            </div>
            <p>{review.comment}</p>
            <span className="muted">
              {review.reviewerName} · {formatDateTime(review.createdAt)}
            </span>
          </article>
        ))}
      </div>

      {isAuthenticated ? (
        <form className="card form" onSubmit={submit}>
          <h3>Write a review</h3>
          {formError ? <ErrorBox message={formError} /> : null}
          {submitted ? <div className="alert alert-success">Thanks! Your review has been posted.</div> : null}
          <label className="field">
            <span className="field-label">Rating</span>
            <select className="input" value={rating} onChange={(event) => setRating(Number(event.target.value))}>
              {[5, 4, 3, 2, 1].map((value) => (
                <option key={value} value={value}>
                  {value} star{value > 1 ? "s" : ""}
                </option>
              ))}
            </select>
          </label>
          <label className="field">
            <span className="field-label">Title</span>
            <input className="input" value={title} onChange={(event) => setTitle(event.target.value)} maxLength={180} />
          </label>
          <label className="field">
            <span className="field-label">Comment</span>
            <textarea
              className="input"
              rows={3}
              required
              value={comment}
              onChange={(event) => setComment(event.target.value)}
              maxLength={2000}
            />
          </label>
          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? "Submitting…" : "Post review"}
          </button>
        </form>
      ) : (
        <p className="muted">Sign in to write a review.</p>
      )}
    </section>
  );
}
