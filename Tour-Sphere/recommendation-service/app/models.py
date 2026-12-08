"""Pydantic schemas mirroring the Java RecommendationDtos payloads.

The Spring backend (RecommendationDtos.PyRequest / PyResponse) exchanges these
structures with this service over JSON using camelCase field names.
"""

from __future__ import annotations

from typing import List, Optional

from pydantic import BaseModel, Field


class UserProfile(BaseModel):
    interests: List[str] = Field(default_factory=list)
    activities: List[str] = Field(default_factory=list)
    budget: Optional[float] = None
    durationDays: Optional[int] = None
    region: Optional[str] = None
    savedDestinationIds: List[int] = Field(default_factory=list)
    season: Optional[str] = None


class Candidate(BaseModel):
    id: int
    name: str
    category: Optional[str] = None
    region: Optional[str] = None
    country: Optional[str] = None
    bestSeason: Optional[str] = None
    averageRating: Optional[float] = None
    summary: Optional[str] = None
    activityTags: List[str] = Field(default_factory=list)
    latitude: Optional[float] = None
    longitude: Optional[float] = None
    heroImageUrl: Optional[str] = None
    slug: Optional[str] = None


class RecommendRequest(BaseModel):
    user: UserProfile
    destinations: List[Candidate]
    limit: int = 6


class RecommendItem(BaseModel):
    destinationId: int
    score: float
    reasons: List[str]


class RecommendResponse(BaseModel):
    modelVersion: str
    generatedAt: str
    items: List[RecommendItem]
