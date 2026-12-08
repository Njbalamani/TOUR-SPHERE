"""TF-IDF + cosine similarity recommendation engine.

The scoring blends a content-based TF-IDF cosine similarity between the user's
interests/activities and each destination's textual profile with lightweight
heuristic boosts (region, season, rating, saved flags). It is deliberately
dependency-free so the service stays small and fast to deploy.
"""

from __future__ import annotations

import math
import re
from typing import Dict, List, Sequence, Set, Tuple

from .models import Candidate, RecommendItem, UserProfile

TOKEN_RE = re.compile(r"[a-z0-9]+")
STOPWORDS = {
    "the", "and", "for", "with", "from", "into", "this", "that", "are", "was",
    "has", "have", "can", "will", "its", "their", "our", "your", "a", "an",
    "of", "to", "in", "on", "at", "by", "or", "as", "is", "be", "it",
}


def tokenize(*values: object) -> List[str]:
    tokens: List[str] = []
    for value in values:
        if value is None:
            continue
        for token in TOKEN_RE.findall(str(value).lower()):
            if len(token) > 2 and token not in STOPWORDS:
                tokens.append(token)
    return tokens


def document_text(candidate: Candidate) -> List[str]:
    return tokenize(
        candidate.name,
        candidate.category,
        candidate.region,
        candidate.country,
        candidate.bestSeason,
        candidate.summary,
        " ".join(candidate.activityTags or []),
    )


def query_tokens(profile: UserProfile) -> List[str]:
    return tokenize(
        " ".join(profile.interests or []),
        " ".join(profile.activities or []),
    )


def build_idf(documents: Sequence[List[str]]) -> Dict[str, float]:
    total = len(documents)
    df: Dict[str, int] = {}
    for doc in documents:
        for term in set(doc):
            df[term] = df.get(term, 0) + 1
    return {term: math.log((total + 1) / (count + 1)) + 1.0 for term, count in df.items()}


def tf_vector(tokens: List[str], idf: Dict[str, float]) -> Dict[str, float]:
    if not tokens:
        return {}
    counts: Dict[str, int] = {}
    for token in tokens:
        counts[token] = counts.get(token, 0) + 1
    length = float(len(tokens))
    vec: Dict[str, float] = {}
    for term, count in counts.items():
        weight = idf.get(term, math.log(2.0) + 1.0)
        vec[term] = (count / length) * weight
    return vec


def cosine(a: Dict[str, float], b: Dict[str, float]) -> float:
    if not a or not b:
        return 0.0
    common = set(a) & set(b)
    if not common:
        return 0.0
    dot = sum(a[t] * b[t] for t in common)
    norm_a = math.sqrt(sum(v * v for v in a.values()))
    norm_b = math.sqrt(sum(v * v for v in b.values()))
    if norm_a == 0.0 or norm_b == 0.0:
        return 0.0
    return dot / (norm_a * norm_b)


def _overlap_reasons(matched: Set[str], limit: int = 4) -> List[str]:
    if not matched:
        return []
    picked = sorted(matched)[:limit]
    return ["Matches your interests: " + ", ".join(picked)]


def recommend(profile: UserProfile, candidates: List[Candidate], limit: int) -> List[RecommendItem]:
    limit = max(1, min(int(limit), 24))
    documents = [document_text(c) for c in candidates]
    idf = build_idf(documents)
    q_tokens = query_tokens(profile)
    q_vec = tf_vector(q_tokens, idf)

    region = (profile.region or "").strip().lower()
    season = (profile.season or "").strip().lower()
    saved = set(profile.savedDestinationIds or [])
    query_terms = set(q_tokens)

    scored: List[Tuple[float, Candidate, List[str]]] = []
    for candidate, tokens in zip(candidates, documents):
        doc_vec = tf_vector(tokens, idf)
        content_score = cosine(q_vec, doc_vec)

        candidate_terms = set(tokens)
        matched = query_terms & candidate_terms

        region_match = bool(region) and region in (candidate.region or "").lower()
        best_season = (candidate.bestSeason or "").lower()
        season_match = bool(season) and season in best_season
        rated = candidate.averageRating or 0.0
        rating_score = min(1.0, max(0.0, rated / 5.0))
        already_saved = candidate.id in saved

        score = 0.60 * content_score
        score += 0.15 * rating_score
        score += 0.10 if region_match else 0.0
        score += 0.10 if season_match else 0.0
        score += 0.03 if already_saved else 0.0
        if not query_terms:
            score += 0.20 * rating_score

        reasons: List[str] = []
        reasons.extend(_overlap_reasons(matched))
        if region_match:
            reasons.append("Located in your preferred region (" + str(candidate.region) + ")")
        if season_match:
            reasons.append("In season during " + str(profile.season))
        if rated >= 4.0:
            reasons.append("Highly rated by visitors (" + f"{rated:.1f}" + "/5)")
        if already_saved:
            reasons.append("Similar to destinations you have already saved")
        if not reasons:
            reasons.append("Recommended based on overall popularity and destination quality")

        scored.append((min(1.0, score), candidate, reasons))

    scored.sort(key=lambda item: item[0], reverse=True)
    return [
        RecommendItem(destinationId=c.id, score=round(s, 4), reasons=reasons)
        for s, c, reasons in scored[:limit]
    ]
