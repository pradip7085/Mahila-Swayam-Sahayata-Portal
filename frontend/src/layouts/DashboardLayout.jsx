import { NavLink } from 'react-router-dom';

export default function DashboardLayout({ title, subtitle, navItems, children }) {
  return (
    <div className="container py-4">
      <div className="mb-4">
        <h2 className="fw-bold text-success mb-1">{title}</h2>
        {subtitle && <p className="text-muted mb-0">{subtitle}</p>}
      </div>
      <div className="row g-4">
        <div className="col-lg-3">
          <div className="sidebar-nav">
            <nav className="nav flex-column">
              {navItems.map((item) => (
                <NavLink key={item.to} to={item.to} className="nav-link d-flex align-items-center gap-2">
                  <i className={`bi ${item.icon}`} />
                  <span>{item.label}</span>
                </NavLink>
              ))}
            </nav>
          </div>
        </div>
        <div className="col-lg-9">{children}</div>
      </div>
    </div>
  );
}
