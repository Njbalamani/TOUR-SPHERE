import { useEffect, useState } from "react";
import { Link, NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";

function useUnreadCount(enabled: boolean): number {
  const [count, setCount] = useState(0);
  useEffect(() => {
    if (!enabled) { setCount(0); return; }
    let cancelled = false;
    const load = () => {
      api.unreadCount().then((r) => { if (!cancelled) setCount(r.count); }).catch(() => undefined);
    };
    load();
    const timer = window.setInterval(load, 30000);
    return () => { cancelled = true; window.clearInterval(timer); };
  }, [enabled]);
  return count;
}

const NAV_LINKS = [
  { to: "/destinations", label: "Destinations" },
  { to: "/businesses", label: "Stays & Tours" },
  { to: "/guides", label: "Guides" },
  { to: "/events", label: "Events" },
  { to: "/activities", label: "Activities" },
  { to: "/planner", label: "Trip Planner" },
];

export default function Layout() {
  const { user, logout, isAuthenticated, hasRole } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const unread = useUnreadCount(isAuthenticated);
  const [menuOpen, setMenuOpen] = useState(false);

  useEffect(() => { setMenuOpen(false); }, [location.pathname]);

  const handleLogout = () => { logout(); navigate("/"); };
  const canSeeDashboard = hasRole("ADMIN", "TOURISM_AUTHORITY", "DESTINATION_MANAGER");

  return (
    <div className="app-shell">
      <header className="navbar">
        <div className="navbar-inner">
          <Link to="/" className="brand">
            <span className="brand-mark">TS</span>
            <span className="brand-name">Tour<span className="brand-accent">Sphere</span></span>
          </Link>
          <button type="button" className="nav-toggle" aria-label="Toggle navigation" onClick={() => setMenuOpen((o) => !o)}>
            <span /><span /><span />
          </button>
          <nav className={menuOpen ? "nav-links open" : "nav-links"}>
            {NAV_LINKS.map((link) => (
              <NavLink key={link.to} to={link.to} className={({ isActive }) => "nav-link" + (isActive ? " active" : "")}>{link.label}</NavLink>
            ))}
            {canSeeDashboard ? <NavLink to="/dashboard" className={({ isActive }) => "nav-link" + (isActive ? " active" : "")}>Dashboard</NavLink> : null}
            {isAuthenticated ? (
              <>
                <NavLink to="/itineraries" className={({ isActive }) => "nav-link" + (isActive ? " active" : "")}>My Trips</NavLink>
                <NavLink to="/recommendations" className={({ isActive }) => "nav-link" + (isActive ? " active" : "")}>For You</NavLink>
                <NavLink to="/bookings" className={({ isActive }) => "nav-link" + (isActive ? " active" : "")}>Bookings</NavLink>
                <NavLink to="/notifications" className={({ isActive }) => "nav-link nav-bell" + (isActive ? " active" : "")}>
                  Alerts{unread > 0 ? <span className="pill-count">{unread}</span> : null}
                </NavLink>
                {hasRole("ADMIN") ? <NavLink to="/audit" className={({ isActive }) => "nav-link" + (isActive ? " active" : "")}>Audit</NavLink> : null}
              </>
            ) : null}
          </nav>
          <div className="nav-account">
            {isAuthenticated && user ? (
              <>
                <Link to="/profile" className="account-name" title={user.email}>{user.fullName}</Link>
                <button type="button" className="btn btn-ghost" onClick={handleLogout}>Sign out</button>
              </>
            ) : (
              <>
                <Link to="/login" className="btn btn-ghost">Sign in</Link>
                <Link to="/register" className="btn btn-primary">Get started</Link>
              </>
            )}
          </div>
        </div>
      </header>
      <main className="content"><Outlet /></main>
      <footer className="footer">
        <div className="footer-inner">
          <div className="footer-brand"><span className="brand-mark sm">TS</span> <strong>TourSphere</strong></div>
          <div className="footer-links">
            <Link to="/destinations">Destinations</Link>
            <Link to="/planner">Trip Planner</Link>
            <Link to="/businesses">Partners</Link>
          </div>
          <span className="muted">© {new Date().getFullYear()} TourSphere. Visitor & sustainability metrics shown are simulated sample data.</span>
        </div>
      </footer>
    </div>
  );
}
