import { Routes, Route } from 'react-router'
import Layout from './components/Layout'
import ClassDispositionPage from './pages/ClassDispositionPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import HomePage from './pages/HomePage'
import HelpPage from './pages/HelpPage'
import RoomPage from './pages/RoomPage'
import TestPage from './pages/TestPage'
import PromoPage from './pages/PromoPage'
import PromoDetailPage from './pages/PromoDetailPage'
import ProfilePage from './pages/ProfilePage'
import PlanTestPage from './pages/PlanTestPage'
import ControlePage from './pages/ControlePage'
import PlacementPage from './pages/PlacementPage'

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<HomePage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/Room" element={<RoomPage />} />
        <Route path="/ClassDisposition" element={<ClassDispositionPage />} />
        <Route path="/Help" element={<HelpPage />} />
        <Route path="/Promo" element={<PromoPage />} />
        <Route path="/Promo/:id" element={<PromoDetailPage />} />
        <Route path="/Profile" element={<ProfilePage />} />
        <Route path="/Test" element={<TestPage />} />
        <Route path="/PlanTest" element={<PlanTestPage />} />
        <Route path="/ControlePage" element={<ControlePage />} />
        <Route path="/PlacementPage" element={<PlacementPage />} />
      </Route>
    </Routes>
  )
}

export default App
