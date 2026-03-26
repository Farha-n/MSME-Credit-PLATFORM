import { useEffect, useState } from 'react'
import api from '../api/client'

function ProfilePage() {
  const [profile, setProfile] = useState({
    businessName: '',
    registrationNumber: '',
    sector: '',
    monthlyRevenue: '',
  })
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    const profileId = localStorage.getItem('msmeProfileId')
    if (!profileId) {
      return
    }
    api.get(`/api/msme/profiles/${profileId}`)
      .then((res) => {
        const data = res.data.data
        setProfile({
          businessName: data.businessName,
          registrationNumber: data.registrationNumber,
          sector: data.sector,
          monthlyRevenue: data.monthlyRevenue,
        })
      })
      .catch(() => {
        localStorage.removeItem('msmeProfileId')
      })
  }, [])

  const submit = async (e) => {
    e.preventDefault()
    setMessage('')
    setError('')
    const payload = { ...profile, monthlyRevenue: Number(profile.monthlyRevenue) }
    const profileId = localStorage.getItem('msmeProfileId')
    try {
      console.log('Saving profile:', { profileId, payload })
      let res
      if (profileId) {
        res = await api.put(`/api/msme/profiles/${profileId}`, payload)
      } else {
        res = await api.post('/api/msme/profiles', payload)
      }
      console.log('Profile saved:', res.data)
      localStorage.setItem('msmeProfileId', res.data.data.id)
      setMessage('Profile saved successfully')
    } catch (err) {
      console.error('Profile save error:', err)
      console.error('Error response:', err?.response)
      setError(err?.response?.data?.message || err.message || 'Failed to save profile')
    }
  }

  return (
    <section className="card">
      <h2>MSME Profile</h2>
      <form onSubmit={submit}>
        <label>Business Name</label>
        <input value={profile.businessName} onChange={(e) => setProfile({ ...profile, businessName: e.target.value })} required />

        <label>Registration Number</label>
        <input value={profile.registrationNumber} onChange={(e) => setProfile({ ...profile, registrationNumber: e.target.value })} required />

        <label>Sector</label>
        <input value={profile.sector} onChange={(e) => setProfile({ ...profile, sector: e.target.value })} required />

        <label>Monthly Revenue</label>
        <input type="number" min="1" value={profile.monthlyRevenue} onChange={(e) => setProfile({ ...profile, monthlyRevenue: e.target.value })} required />

        {message && <p className="success">{message}</p>}
        {error && <p className="error">{error}</p>}

        <button type="submit">Save Profile</button>
      </form>
    </section>
  )
}

export default ProfilePage
