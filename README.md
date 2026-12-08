# Physical Twin Simulation Toolchain (PTST) 
PTST contains two main components: 
- Physical Twin Domain Specific Language (PTDSL),
- Physical Twin Simulator (PTS).

## Usage
An unavailable system component can be modeled as a rule-based production system with PTDSL. This also supports running communication through OPC-UA, MQTT, websocket, and SocketIO protocols. With the PTDSL library, these models can be saved as .ptem-files. These files can be loaded using PTS. PTS provides the execution engine for the model with a model-view-controller architecture. After loading a model, a view with two logs and a live state is shown. The model can then be executed, stopped, and paused to see the state change and the communication clients communicate with external components. State variables can be mutated by the user when paused or not running. The model can also always be viewed with the GUI.

This was created for a master's thesis at Eindhoven University of Technology.
