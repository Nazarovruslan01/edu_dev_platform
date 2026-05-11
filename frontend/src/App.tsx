import { Routes, Route } from 'react-router-dom'
import Layout from './components/Layout'
import Home from './pages/Home'
import Courses from './pages/Courses'
import CourseDetail from './pages/CourseDetail'
import Editor from './pages/Editor'
import Login from './pages/Login'
import AssignmentSubmit from './pages/AssignmentSubmit'

function App() {
  return (
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<Home />} />
        <Route path="courses" element={<Courses />} />
        <Route path="courses/:id" element={<CourseDetail />} />
        <Route path="editor" element={<Editor />} />
        <Route path="assignments/:id/submit" element={<AssignmentSubmit />} />
        <Route path="login" element={<Login />} />
      </Route>
    </Routes>
  )
}

export default App
