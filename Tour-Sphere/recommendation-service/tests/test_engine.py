from app.engine import recommend
from app.models import Candidate, UserProfile


def _candidate(**kwargs) -> Candidate:
    base = dict(
        id=kwargs.pop("id"),
        name=kwargs.pop("name"),
        category=kwargs.get("category"),
        region=kwargs.get("region"),
        country=kwargs.get("country"),
        bestSeason=kwargs.get("bestSeason"),
        averageRating=kwargs.get("averageRating"),
        summary=kwargs.get("summary"),
        activityTags=kwargs.get("activityTags", []),
    )
    return Candidate(**base)


def test_recommend_ranks_matching_destination_first():
    profile = UserProfile(
        interests=["hiking", "culture"],
        activities=["Hiking"],
        region="Alberta",
        season="summer",
    )
    candidates = [
        _candidate(id=1, name="Banff National Park", category="Nature", region="Alberta",
                   bestSeason="Summer", averageRating=4.8, summary="Alpine trails and lakes",
                   activityTags=["Hiking", "Water"]),
        _candidate(id=2, name="Kyoto Gion", category="Heritage", region="Kansai",
                   bestSeason="Spring", averageRating=4.5, summary="Temples and culture",
                   activityTags=["Culture"]),
    ]

    items = recommend(profile, candidates, limit=2)

    assert items[0].destinationId == 1
    assert items[0].score >= items[1].score
    assert len(items) == 2


def test_recommend_respects_limit():
    profile = UserProfile(interests=["beach"])
    candidates = [
        _candidate(id=i, name=f"Destination {i}", category="Coastal", region="X",
                   bestSeason="Summer", averageRating=4.0, summary="beach sun")
        for i in range(1, 10)
    ]

    items = recommend(profile, candidates, limit=3)

    assert len(items) == 3


def test_empty_interests_still_returns_results():
    profile = UserProfile()
    candidates = [
        _candidate(id=1, name="Alpha", averageRating=4.9, summary="great"),
        _candidate(id=2, name="Beta", averageRating=2.0, summary="meh"),
    ]

    items = recommend(profile, candidates, limit=5)

    assert len(items) == 2
    assert items[0].destinationId == 1
