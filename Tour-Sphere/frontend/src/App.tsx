import { Route, Routes } from "react-router-dom";
import Layout from "./components/Layout";
import ProtectedRoute from "./components/ProtectedRoute";
import ActivitiesPage from "./pages/ActivitiesPage";
import AuditPage from "./pages/AuditPage";
import BookingsPage from "./pages/BookingsPage";
import BusinessDetailPage from "./pages/BusinessDetailPage";
import BusinessesPage from "./pages/BusinessesPage";
import DashboardPage from "./pages/DashboardPage";
import DestinationDetailPage from "./pages/DestinationDetailPage";
import DestinationsPage from "./pages/DestinationsPage";
import EventDetailPage from "./pages/EventDetailPage";
import EventsPage from "./pages/EventsPage";
import GuideDetailPage from "./pages/GuideDetailPage";
import GuidesPage from "./pages/GuidesPage";
import HomePage from "./pages/HomePage";
import ItinerariesPage from "./pages/ItinerariesPage";
import ItineraryDetailPage from "./pages/ItineraryDetailPage";
import LoginPage from "./pages/LoginPage";
import NotFoundPage from "./pages/NotFoundPage";
import NotificationsPage from "./pages/NotificationsPage";
import PlannerPage from "./pages/PlannerPage";
import ProfilePage from "./pages/ProfilePage";
import RecommendationsPage from "./pages/RecommendationsPage";
import RegisterPage from "./pages/RegisterPage";
import SharedItineraryPage from "./pages/SharedItineraryPage";

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<HomePage />} />
        <Route path="destinations" element={<DestinationsPage />} />
        <Route path="destinations/:slug" element={<DestinationDetailPage />} />
        <Route path="businesses" element={<BusinessesPage />} />
        <Route path="businesses/:id" element={<BusinessDetailPage />} />
        <Route path="guides" element={<GuidesPage />} />
        <Route path="guides/:id" element={<GuideDetailPage />} />
        <Route path="events" element={<EventsPage />} />
        <Route path="events/:id" element={<EventDetailPage />} />
        <Route path="activities" element={<ActivitiesPage />} />
        <Route path="planner" element={<PlannerPage />} />
        <Route path="shared/:token" element={<SharedItineraryPage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />

        <Route path="dashboard" element={<ProtectedRoute roles={["ADMIN", "TOURISM_AUTHORITY", "DESTINATION_MANAGER"]}><DashboardPage /></ProtectedRoute>} />
        <Route path="itineraries" element={<ProtectedRoute><ItinerariesPage /></ProtectedRoute>} />
        <Route path="itineraries/:id" element={<ProtectedRoute><ItineraryDetailPage /></ProtectedRoute>} />
        <Route path="recommendations" element={<ProtectedRoute><RecommendationsPage /></ProtectedRoute>} />
        <Route path="bookings" element={<ProtectedRoute><BookingsPage /></ProtectedRoute>} />
        <Route path="notifications" element={<ProtectedRoute><NotificationsPage /></ProtectedRoute>} />
        <Route path="profile" element={<ProtectedRoute><ProfilePage /></ProtectedRoute>} />
        <Route path="audit" element={<ProtectedRoute roles={["ADMIN"]}><AuditPage /></ProtectedRoute>} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}
