import { useState } from "react"

function HelpPage() {
  const [tutoSelected, setTutoSelected] = useState<number | null>(null)
  return (
    <div>
      <h1 className='text-4xl text-center pt-5 pb-10 text-[#4D4D4D]'>Tutoriels</h1>
      <div className="flex flex-col mx-[20%]"> 
        <div className="flex space-between bg-gray-200 border-1 border-gray-500">
          <h2 onClick={() => setTutoSelected(1)} className="flex-1 text-center border-1 border-gray-500 py-3 hover:bg-gray-300">Promotions</h2>
          <h2 onClick={() => setTutoSelected(2)} className="flex-1 text-center border-1 border-gray-500 py-3 hover:bg-gray-300">Salles</h2>
          <h2 onClick={() => setTutoSelected(3)} className="flex-1 text-center border-1 border-gray-500 py-3 hover:bg-gray-300">Plans</h2>
          <h2 onClick={() => setTutoSelected(4)} className="flex-1 text-center border-1 border-gray-500 py-3 hover:bg-gray-300">Profil</h2>
        </div>
        <div className="bg-gray-200">
          <div className={`${tutoSelected == 1 ? '' : 'hidden'}`}>
            <img src="/tuto/promo.png" alt="" />
            <h3 className="text-center my-5 text-xl">Gestion et creation des promotions</h3>
          </div>
          <div className={`${tutoSelected == 2 ? '' : 'hidden'}`}>
            <img src="/tuto/salle.png" alt="" />
            <h3 className="text-center my-5 text-xl">Gestion et creation des salles</h3>
          </div>
          <div className={`${tutoSelected == 3 ? '' : 'hidden'}`}>
            <h3 className="text-center my-5 text-xl">Gestion et creation des plans</h3>
          </div>
          <div className={`${tutoSelected == 4 ? '' : 'hidden'}`}>
            <h3 className="text-center my-5 text-xl">Gestion du profil</h3>
          </div>
        </div>
      </div>
    </div>
  )
}
export default HelpPage
