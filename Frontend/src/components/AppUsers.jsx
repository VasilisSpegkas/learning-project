import { useState } from 'react'

// Shows a button that loads all appUsers from the Spring API and lists their names
function AppUsers() {
    // Include setName so typing in the input updates this state
    const [name, setName] = useState('')
    // The list of appUsers. Starts empty; setAppUsers replaces it and makes React redraw
    const [appUsers, setAppUsers] = useState([])
    // An error message to show on screen. Empty text means "no error"
    const [error, setError] = useState('')

    // Runs when the form is submitted: sends the new user's name to Spring
    function addAppUser(event) {
        // Stop the browser from refreshing the whole page on form submit
        event.preventDefault()
        setError('')

        // URL goes first; method, headers, and JSON body go in the second argument
        fetch('http://localhost:8080/app-users', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            // Turn the JavaScript object { name } into JSON text for Spring
            body: JSON.stringify({ name })
        })
          .then(response => {
            if (!response.ok) {
              throw new Error('Request failed with status ' + response.status)
            }
            return response.json()
          })
          .then(savedUser => {
            // Add the newly saved user to the existing list so React redraws it
            setAppUsers([...appUsers, savedUser])
            // Clear the text box after saving
            setName('')
          })
          .catch(err => setError(err.message))
    }

    // Runs when the button is clicked: asks Spring for all appUsers
    function loadAppUsers() {
        // Clear any error from a previous click
        setError('')

        fetch('http://localhost:8080/app-users')
          .then(response => {
            // fetch doesn't fail on errors like 401, so we check the status ourselves
            if (!response.ok) {
              throw new Error('Request failed with status ' + response.status)
            }
            // Turn the JSON reply into a JavaScript array
            return response.json()
          })
          // Save the appUsers; this updates the screen
          .then(data => setAppUsers(data))
          // Network problem, or the error thrown above: show its message
          .catch(err => setError(err.message))
    }

    // A component must return one parent element, so everything sits inside this div
    return (
        <div>
          {/* Form for adding a new user */}
          <form onSubmit={addAppUser}>
            <input
              type="text"
              placeholder="Enter user name"
              value={name}
              onChange={event => setName(event.target.value)}
              required
            />
            <button type="submit">Add appUser</button>
          </form>

          {/* Pass loadAppUsers without parentheses, so it runs on click, not on every redraw */}
          <button onClick={loadAppUsers}>Fetch appUsers</button>

          {/* Only shows when error has text */}
          {error && <p>Error: {error}</p>}

          <ul>
            {/* Turn each user into a list item; key lets React track each one */}
            {appUsers.map(user => (
              <li key={user.id}>{user.name}</li>
            ))}
          </ul>
        </div>
    )
}

// Lets other files import this component, e.g. App.jsx
export default AppUsers
