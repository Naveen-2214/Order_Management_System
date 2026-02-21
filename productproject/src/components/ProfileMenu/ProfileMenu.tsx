import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router";
import { useAuth } from "../../context/AuthContext";
import "./ProfileMenu.css";

// ProfileMenu Component
const ProfileMenu = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);

  // Close the menu when clicking outside
  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
        setOpen(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  if (!user) return null;

  return (
    <div className="profile-menu" ref={menuRef}>
      <button className="profile-btn" onClick={() => setOpen(!open)}>
            {(user?.name) ? user?.name.charAt(0).toUpperCase(): '☰' }
        <div></div>
      </button>

      {open && (
        <div className="profile-dropdown">
          <div className="profile-info">
            <strong className="role">{user?.name}</strong>
          </div>

          <hr />

          <button onClick={() => navigate("/profile")}>Profile</button>
          {user?.role === 'CUSTOMER' && (
            <button onClick={() => navigate("/orders")}>My Orders</button>
          )}

          <button
            className="logout"
            onClick={() => {
              logout();
              navigate("/", { replace: true });
            }}
          >
            Logout
          </button>
        </div>
      )}
    </div>
  );
};

export default ProfileMenu;
