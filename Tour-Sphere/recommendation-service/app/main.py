"""FastAPI entrypoint for the TourSphere recommendation service.

Exposes:
  POST /recommend  -> ranked destination recommendations (TF-IDF + cosine)
  GET  /health     -> liveness probe

The Spring backend calls /recommend (see RecommendationService.java). When this
service is unavailable the backend transparently falls back to its own heuristic
scorer, so this service is an optional enhancement, not a hard dependency.
"""

from __future__ import annotations

from datetime import datetime, timezone

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from . import __version__
from .engine import recommend
from .models import RecommendRequest, RecommendResponse

MODEL_VERSION = "tfidf-cosine-v1"

app = FastAPI(
    title="TourSphere Recommendation Service",
    version=__version__,
    description="Content-based destination recommendations (TF-IDF + cosine similarity).",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/health")
def health() -> dict:
    return {"status": "ok", "service": "toursphere-recommendation", "modelVersion": MODEL_VERSION}


@app.post("/recommend", response_model=RecommendResponse)
def recommend_endpoint(request: RecommendRequest) -> RecommendResponse:
    items = recommend(request.user, request.destinations, request.limit)
    return RecommendResponse(
        modelVersion=MODEL_VERSION,
        generatedAt=datetime.now(timezone.utc).isoformat(),
        items=items,
    )
