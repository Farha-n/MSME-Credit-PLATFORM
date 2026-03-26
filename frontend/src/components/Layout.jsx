import { NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

function Layout() {
  const { email, role, logout } = useAuth()

  return (
    <div className="shell">
      <header className="topbar">
        <div>
          <h1>MSME Credit Platform</h1>
          <p>{email} | {role}</p>
        </div>
        <button onClick={logout}>Logout</button>
      </header>

      <nav className="nav">
        <NavLink to="/profile">Profile</NavLink>
        <NavLink to="/transactions">Transactions</NavLink>
        <NavLink to="/loan">Loan</NavLink>
        <NavLink to="/results">Results</NavLink>
      </nav>

      <main>
        <Outlet />
      </main>
    </div>
  )
}

export default Layout
